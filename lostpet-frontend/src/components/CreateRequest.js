import React, { useState } from "react";
import { lostCreateApiCall, lostImageCreateApiCall } from "./ApiCalls";
import DatePicker from "react-datepicker";

const PostForm = () => {
  const [formData, setFormData] = useState({
    origin: "",
    data: "",
    lat: null,
    lon: null,
    reported_at: new Date(),
  });

  const [response, setResponse] = useState("");
  const [error, setError] = useState("");
  const [file, setFile] = useState(null);
  const [imageUrl, setImageUrl] = useState(null);
  const [latLon, setLatLon] = useState("");

  async function getImageFromURL(imageUrl) {
    fetch(imageUrl)
      .then((res) => res.blob())
      .then((blob) => {
        const file = new File([blob], "filename.jpg", {
          type: "image/jpeg",
        });
        setFile(file);
      });
  }

  const onFileChange = (e) => {
    setImageUrl("");
    const files = e.target.files;
    setFile(files.length ? files[0] : null);
  };

  const onUrlChange = (e) => {
    setImageUrl(e.target.value);
    getImageFromURL(e.target.value);
  };

  // Handle input changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleLatLonChange = (e) => {
    const latLon = e.target.value;
    setLatLon(latLon);
    const latLonArr = latLon.split(",");

    setFormData((prev) => ({
      ...prev,
      lat: latLonArr[0].trim(),
      lon: latLonArr[1].trim(),
    }));
  };

  const handleReportDateChange = (date) => {
    setFormData((prev) => ({
      ...prev,
      reported_at: date,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      const res = await lostCreateApiCall(formData);
      setResponse(`Success: Created`);
      setError("");
      const parts = res.headers["location"].split("/");
      await lostImageCreateApiCall(parts[parts.length - 1], file);
      setFormData({
        origin: "",
        data: "",
        lat: "",
        lon: "",
        reported_at: new Date(),
      });
      setImageUrl("");
      setFile(null);
      setLatLon("");
    } catch (err) {
      setError(`Error: ${err.response ? err.response.data : err.message}`);
      setResponse("");
    }
  };

  return (
    <div className="container">
      <h2 className="pageTitle">Create Lost</h2>
      <form onSubmit={handleSubmit} style={{ maxWidth: "600px" }}>
        <div className="mb-3">
          <label for="formFile" className="form-label">
            Attach Image
          </label>
          <input
            className="form-control"
            type="file"
            id="formFile"
            onChange={onFileChange}
          />
        </div>

        <div className="mb-3">
          <label for="formUrl" className="form-label">
            Or paste URL
          </label>
          <input
            type="text"
            className="form-control"
            id="formUrl"
            name="formUrl"
            value={imageUrl}
            onChange={onUrlChange}
          />
        </div>
        <div className="mb-3">
          {file !== null && (
            <img
              src={window.URL.createObjectURL(file)}
              className="card-img-top"
              alt="..."
            />
          )}
        </div>
        <div className="mb-3">
          <label for="latLon" className="form-label">
            Latitude, Longitude
          </label>
          <input
            type="text"
            className="form-control"
            id="latLon"
            name="latLon"
            value={latLon}
            onChange={handleLatLonChange}
          />
        </div>
        <div className="mb-3">
          <label for="lat" className="form-label">
            Latitude
          </label>
          <input
            type="text"
            className="form-control"
            id="lat"
            name="lat"
            value={formData.lat}
            onChange={handleChange}
          />
        </div>
        <div className="mb-3">
          <label for="lon" className="form-label">
            Longitude
          </label>
          <input
            type="text"
            className="form-control"
            id="lon"
            name="lon"
            value={formData.lon}
            onChange={handleChange}
          />
        </div>

        <div className="mb-3">
          <label for="source" className="form-label">
            Source
          </label>
          <input
            type="text"
            className="form-control"
            id="source"
            name="origin"
            value={formData.origin}
            onChange={handleChange}
          />
        </div>

        <div className="mb-3">
          <label for="comment" className="form-label">
            Comment
          </label>
          <textarea
            className="form-control"
            id="comment"
            name="data"
            value={formData.data}
            rows="10"
            onChange={handleChange}
          />
        </div>
        <div className="mb-3">
          <label for="report_date" className="form-label">
            Report Date
          </label>
          <p />
          <DatePicker
            id="report_date"
            name="report_date"
            selected={formData.reported_at}
            dateFormat="yyyy-MM-dd H:mm"
            timeFormat="H:mm"
            showTimeSelect
            onChange={(date) => handleReportDateChange(date)}
          />
        </div>

        <button type="submit" className="btn mainBtn">
          Submit
        </button>
      </form>
      {response && <p style={{ color: "green" }}>{response}</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
};

export default PostForm;
