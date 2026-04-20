import React, { useRef, useState } from "react";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faCamera, faRepeat } from "@fortawesome/free-solid-svg-icons";
import { Camera } from "react-camera-pro";
import { useGeolocated } from "react-geolocated";
import axios from "axios";
import { detectedCreateApiCall, detectedImageCreateApiCall } from "./ApiCalls";

const WebcamCapture = () => {
  const webcamRef = useRef(null);
  const [imageSrc, setImageSrc] = useState(null);
  const [file, setFile] = useState(null);

  const capture = React.useCallback(() => {
    const img = webcamRef.current.takePhoto();
    setImageSrc(img);
    fetch(img)
      .then((res) => res.blob())
      .then((blob) => {
        const file = new File([blob], "filename.jpg", {
          type: "image/jpeg",
        });
        setFile(file);
      });
  }, [webcamRef]);

  const { coords, isGeolocationAvailable, isGeolocationEnabled } =
    useGeolocated({
      positionOptions: {
        enableHighAccuracy: false,
      },
      userDecisionTimeout: 5000,
      onSuccess: (position) => {
        if (position.coords) {
          setFormData((prev) => ({
            ...prev,
            lat: position.coords.latitude,
            lon: position.coords.longitude,
          }));
        }
      },
    });

  const [formData, setFormData] = useState({
    origin: "website",
    lat: null,
    lon: null,
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const deletePhoto = () => {
    setImageSrc(null);
  };

  // Handle form submission
  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await detectedCreateApiCall(formData);
      const parts = res.headers["location"].split("/");
      await detectedImageCreateApiCall(parts[parts.length - 1], file);
      setImageSrc(null);
    } catch (err) {
      console.log(`Error: ${err.response ? err.response.data : err.message}`);
    }
  };
  const [numberOfCameras, setNumberOfCameras] = useState(0);

  return (
    <div className="cameraView">
      {imageSrc == null ?
        <div className="cameraWrapper">
          <Camera
            ref={webcamRef}
            numberOfCamerasCallback={setNumberOfCameras}
            aspectRatio={3 / 4}
            facingMode="environment"
          />
          <div className="gap-2 buttonsBlock">
            <button
              type="button"
              className="btn captureBtn"
              onClick={capture}>
              <FontAwesomeIcon icon={faCamera} />
            </button>
            <button
              className="btn switchCameraBtn"
              hidden={numberOfCameras <= 1}
              onClick={() => {
                webcamRef.current.switchCamera();
              }}>
              <FontAwesomeIcon icon={faRepeat} />
            </button>
          </div>
        </div>
        :
        <div className="sendPhotoFormWrapper">
          <img src={imageSrc} className="card-img-top" alt="..." />
          <button className="btn mainBtn anotherPhoto" onClick={deletePhoto}>Make Another Photo</button>
          <form onSubmit={handleSubmit} className="sendPhotoForm">
            <div className="mb-3">
              <label for="formLat" className="form-label">
                Latitude
              </label>
              <input
                type="text"
                className="form-control"
                id="formLat"
                value={formData.lat}
                onChange={handleChange}
                disabled
              />
            </div>
            <div className="mb-3">
              <label for="formLon" className="form-label">
                Longitude
              </label>
              <input
                type="text"
                className="form-control"
                id="formLon"
                value={formData.lon}
                onChange={handleChange}
                disabled
              />
            </div>

            <button type="submit" className="btn mainBtn">
              Submit
            </button>
          </form>
        </div>
      }
    </div>
  );
};

export default WebcamCapture;
