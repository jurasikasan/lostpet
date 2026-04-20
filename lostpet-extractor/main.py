import json
import logging
import os
import tempfile
import time

import cv2
import numpy as np
import requests
from kafka import KafkaConsumer, KafkaProducer
from keras.api.applications.resnet50 import ResNet50, preprocess_input

logging.basicConfig(level=logging.INFO, format='%(asctime)s %(levelname)s %(message)s')
log = logging.getLogger(__name__)

log.info("Loading embedding model (ResNet50)...")
embedding_model = ResNet50(weights='imagenet', include_top=False, pooling='avg')
log.info("Model loaded.")

KAFKA_BOOTSTRAP_SERVERS = os.environ.get('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092')
KAFKA_SECURITY_PROTOCOL = os.environ.get('KAFKA_SECURITY_PROTOCOL', 'PLAINTEXT')
KAFKA_SASL_MECHANISM    = os.environ.get('KAFKA_SASL_MECHANISM', 'PLAIN')
KAFKA_SASL_USERNAME     = os.environ.get('KAFKA_SASL_USERNAME', '')
KAFKA_SASL_PASSWORD     = os.environ.get('KAFKA_SASL_PASSWORD', '')
KAFKA_CONSUMER_GROUP    = os.environ.get('KAFKA_CONSUMER_GROUP', 'lostpet-extractor')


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


def extract_embedding(img_crop) -> list:
    img_resized = cv2.resize(img_crop, (224, 224))
    img_array = np.expand_dims(img_resized, axis=0)
    img_array = preprocess_input(img_array)
    embedding = embedding_model.predict(img_array, verbose=0)
    return embedding.flatten().tolist()


def process_message(producer, msg):
    data     = msg.value
    image_id = data['id']
    file_url = data['file']
    box      = data['box']
    log.info("Processing image id=%s url=%s box=%s", image_id, file_url, box)

    image_path = download_image(file_url)
    try:
        image = cv2.imread(image_path)
        x1, y1, x2, y2 = box
        pet_crop  = image[y1:y2, x1:x2]
        embedding = extract_embedding(pet_crop)
    finally:
        os.remove(image_path)

    producer.send('pet-extracted', {**data, 'embedding': embedding}, msg.key)
    log.info("Embedding extracted for id=%s (dim=%d)", image_id, len(embedding))


if __name__ == '__main__':
    auth = kafka_auth_params()
    while True:
        try:
            consumer = KafkaConsumer(
                'pet-detected',
                bootstrap_servers=[KAFKA_BOOTSTRAP_SERVERS],
                auto_offset_reset='earliest',
                enable_auto_commit=True,
                group_id=KAFKA_CONSUMER_GROUP,
                max_poll_records=5,
                max_poll_interval_ms=1_800_000,
                value_deserializer=lambda m: json.loads(m.decode('utf-8')),
                **auth,
            )
            producer = KafkaProducer(
                bootstrap_servers=[KAFKA_BOOTSTRAP_SERVERS],
                value_serializer=lambda m: json.dumps(m).encode('utf-8'),
                **auth,
            )
            log.info("Kafka connected. Waiting for messages on 'pet-detected'...")
            for msg in consumer:
                try:
                    process_message(producer, msg)
                except Exception as e:
                    log.exception("Error processing message: %s", e)
        except Exception as e:
            log.exception("Kafka connection error: %s — retrying in 5s", e)
            time.sleep(5)
