import json
import logging
import os
import tempfile
import time

import cv2
import requests
import tensorflow as tf
from kafka import KafkaConsumer, KafkaProducer

logging.basicConfig(level=logging.INFO, format='%(asctime)s %(levelname)s %(message)s')
log = logging.getLogger(__name__)

model_path = "models/faster_rcnn_resnet50"
log.info("Loading detection model from %s ...", model_path)
detection_model = tf.saved_model.load(model_path)
log.info("Model loaded.")

COCO_DOG_CLASS = 18
COCO_CAT_CLASS = 17
DETECTION_THRESHOLD = 0.9

KAFKA_BOOTSTRAP_SERVERS = os.environ.get('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092')
KAFKA_SECURITY_PROTOCOL = os.environ.get('KAFKA_SECURITY_PROTOCOL', 'PLAINTEXT')
KAFKA_SASL_MECHANISM    = os.environ.get('KAFKA_SASL_MECHANISM', 'PLAIN')
KAFKA_SASL_USERNAME     = os.environ.get('KAFKA_SASL_USERNAME', '')
KAFKA_SASL_PASSWORD     = os.environ.get('KAFKA_SASL_PASSWORD', '')
KAFKA_CONSUMER_GROUP    = os.environ.get('KAFKA_CONSUMER_GROUP', 'lostpet-detector')


def kafka_auth_params():
    if KAFKA_SECURITY_PROTOCOL == 'PLAINTEXT':
        return {}
    return {
        'security_protocol': KAFKA_SECURITY_PROTOCOL,
        'sasl_mechanism': KAFKA_SASL_MECHANISM,
        'sasl_plain_username': KAFKA_SASL_USERNAME,
        'sasl_plain_password': KAFKA_SASL_PASSWORD,
    }


def download_image(url: str) -> str:
    """Download image from URL to a temp file. Returns the temp file path."""
    suffix = '.' + url.split('.')[-1].split('?')[0]
    tmp = tempfile.NamedTemporaryFile(delete=False, suffix=suffix)
    with requests.get(url, stream=True, timeout=30) as r:
        r.raise_for_status()
        for chunk in r.iter_content(8192):
            tmp.write(chunk)
    tmp.close()
    return tmp.name


def detect_objects(image_path: str):
    img = cv2.imread(image_path)
    img_rgb = cv2.cvtColor(img, cv2.COLOR_BGR2RGB)
    input_tensor = tf.convert_to_tensor(img_rgb)[tf.newaxis, ...]
    output = detection_model(input_tensor)
    return img, output


def process_message(producer, msg):
    image_id = msg.value['id']
    file_url  = msg.value['file']
    log.info("Processing image id=%s url=%s", image_id, file_url)

    image_path = download_image(file_url)
    try:
        original_image, output = detect_objects(image_path)
    finally:
        os.remove(image_path)

    detection_boxes   = output['detection_boxes'][0].numpy()
    detection_scores  = output['detection_scores'][0].numpy()
    detection_classes = output['detection_classes'][0].numpy()
    h, w, _ = original_image.shape

    for i in range(len(detection_scores)):
        score = float(detection_scores[i])
        cls   = float(detection_classes[i])
        if score >= DETECTION_THRESHOLD and cls in [COCO_DOG_CLASS, COCO_CAT_CLASS]:
            y1, x1, y2, x2 = detection_boxes[i]
            box = [int(x1 * w), int(y1 * h), int(x2 * w), int(y2 * h)]
            log.info("Pet detected: id=%s class=%s score=%.2f box=%s", image_id, cls, score, box)
            producer.send('pet-detected', {
                'id':    image_id,
                'file':  file_url,
                'box':   box,
                'score': score,
                'class': cls,
            }, msg.key)
            return

    log.info("No pet detected: id=%s", image_id)
    producer.send('no-pet-detected', {'id': image_id, 'file': file_url}, msg.key)


if __name__ == '__main__':
    auth = kafka_auth_params()
    while True:
        try:
            consumer = KafkaConsumer(
                'image-created',
                bootstrap_servers=[KAFKA_BOOTSTRAP_SERVERS],
                auto_offset_reset='earliest',
                enable_auto_commit=True,
                group_id=KAFKA_CONSUMER_GROUP,
                max_poll_records=5,
                max_poll_interval_ms=1_800_000,
                value_deserializer=lambda x: json.loads(x.decode('utf-8')),
                **auth,
            )
            producer = KafkaProducer(
                bootstrap_servers=[KAFKA_BOOTSTRAP_SERVERS],
                value_serializer=lambda m: json.dumps(m).encode('utf-8'),
                **auth,
            )
            log.info("Kafka connected. Waiting for messages on 'image-created'...")
            for msg in consumer:
                try:
                    process_message(producer, msg)
                except Exception as e:
                    log.exception("Error processing message: %s", e)
        except Exception as e:
            log.exception("Kafka connection error: %s — retrying in 5s", e)
            time.sleep(5)
