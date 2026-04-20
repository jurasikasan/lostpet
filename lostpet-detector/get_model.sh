mkdir -p models/faster_rcnn_resnet50
wget -O models/faster_rcnn_resnet50/model.tar.gz "https://storage.googleapis.com/tfhub-modules/tensorflow/faster_rcnn/resnet50_v1_640x640/1.tar.gz"

tar -xvf models/faster_rcnn_resnet50/model.tar.gz -C models/faster_rcnn_resnet50
