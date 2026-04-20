import React, { useEffect, useState } from "react";
import ReactPaginate from "react-paginate";
import { Modal } from "react-bootstrap";
import Button from "react-bootstrap/Button";
import Carousel from "react-bootstrap/Carousel";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";
import { MapContainer, TileLayer, Marker, Popup } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";

import Select from "react-select";
import {
  lostDeleteApiCall,
  lostEditApiCall,
  lostImagesListApiCall,
  lostListApiCall,
  detectedListApiCall,
  lostDetailstApiCall,
} from "./ApiCalls";

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: require("leaflet/dist/images/marker-icon-2x.png"),
  iconUrl: require("leaflet/dist/images/marker-icon.png"),
  shadowUrl: require("leaflet/dist/images/marker-shadow.png"),
});

var currentIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-green.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png",
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

var lostIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-red.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png",
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

var detectedIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-blue.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png",
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

const GetList = () => {
  const [page, setPage] = useState({ page: 0, size: 12, empty: true });
  const [current, setCurrent] = useState({});
  const [currentDetected, setCurrentDetected] = useState(null);
  const [images, setImages] = useState([]);
  const [similarLost, setSimilarLost] = useState([]);
  const [similarFound, setSimilarFound] = useState([]);
  const [show, setShow] = useState(false);
  const [startDate, setStartDate] = useState(
    new Date(new Date().getTime() - 20 * 24 * 60 * 60 * 1000),
  );
  const [status, setStatus] = useState({ value: "NEW", label: "NEW" });

  const options = [
    { value: "ALL", label: "ALL" },
    { value: "NEW", label: "NEW" },
    { value: "FOUND", label: "FOUND" },
  ];
  const optionsEdit = [
    { value: "NEW", label: "NEW" },
    { value: "FOUND", label: "FOUND" },
  ];
  const handleClose = () => setShow(false);
  const handleSave = async () => {
    try {
      const reportedAt = new Date(
        Date.parse(current.reported_at.replace(" ", "T") + "Z"),
      );
      current.reported_at = reportedAt;
      const createdAt = new Date(
        Date.parse(current.created_at.replace(" ", "T") + "Z"),
      );
      current.created_at = createdAt;
      const res = await lostEditApiCall(current);
    } catch (err) {
      console.log(err);
    }
    setShow(false);
    getPage();
  };

  const handleDelete = async () => {
    try {
      const res = await lostDeleteApiCall(current.id);
    } catch (err) { }
    setShow(false);
    getPage();
  };

  const handleOpen = (item) => {
    setCurrent({});
    setImages([]);
    setSimilarLost([]);
    setSimilarFound([]);
    lostDetailstApiCall(item.id)
      .then((response) => {
        setCurrent({
          ...item,
          statusItem: { value: item.status, label: item.status },
        });
        setSimilarLost(response.data.suggestions_lost);
        setSimilarFound(response.data.suggestions_found);
      })
      .catch((error) => console.error("Error fetching data:", error));
    lostImagesListApiCall(item.id)
      .then((response) => setImages(response.data))
      .catch((error) => console.error("Error fetching data:", error));

    const date = new Date(
      Date.parse(item.reported_at.replace(" ", "T") + "Z") -
      24 * 60 * 60 * 1000,
    );
    // detectedListApiCall({
    //   center_lat: item.lat,
    //   center_lon: item.lon,
    //   distance: 2000,
    //   dateFrom: date,
    // })
    //   .then((response) => setCurrentDetected(response.data))
    //   .catch((error) => console.error("Error fetching data:", error));

    setShow(true);
  };

  const getPage = () => {
    lostListApiCall({
      page: page["page"],
      size: page["size"],
      dateFrom: startDate,
      status: status.value,
    })
      .then((response) => setPage(response.data))
      .catch((error) => console.error("Error fetching data:", error));
  };

  const handlePageClick = (event) => {
    page.page = event.selected;
    getPage();
  };

  useEffect(() => {
    getPage();
  }, [startDate, status]);

  return (
    <div className="container">
      <Modal
        show={show}
        onHide={handleClose}
        size="lg"
        aria-labelledby="contained-modal-title-vcenter"
        centered
        fullscreen
        scrollable="false">
        <Modal.Header closeButton>
          <Modal.Title>{current.id}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Carousel variant="dark">
            {images.map((image) => (
              <Carousel.Item key={image.id}>
                <div
                  className="cardImage">
                  <img
                    src={image.original_file}
                    alt="..."
                    className="mx-auto d-block" />
                </div>
                <Carousel.Caption></Carousel.Caption>
              </Carousel.Item>
            ))}
          </Carousel>
          <h1>Lost {current.reported_at} </h1>
          {current && similarFound && (
            <>
              <h1>Suggestions Found</h1>
              <div className="row row-cols-2 row-cols-md-5 g-4 cardList">
                {similarFound.map((item) => (
                  <div className="col" key={item.id}>
                    <div className="card">
                    <div
                        className="cardImage"
                        style={{ backgroundImage: `url(${item.thumbnail})` }}></div>
                      <div className="card-body">
                        <h5 className="card-title">
                          {parseInt((1 - item.similarity) * 100)}% match
                        </h5>
                        <h5>ID {item.report_id}</h5>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </>
          )}
          {current && similarLost && (
            <>
              <h1>Suggestions Lost</h1>
              <div className="row row-cols-2 row-cols-md-5 g-4 cardList">
                {similarLost.map((item) => (
                  <div className="col" key={item.id}>
                    <div className="card">
                      <div
                        className="cardImage"
                        style={{ backgroundImage: `url(${item.thumbnail})` }}></div>
                      <div className="card-body">
                        <h5 className="card-title">
                          {parseInt((1 - item.similarity) * 100)}% match
                        </h5>
                        <h5>ID {item.request_id}</h5>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </>
          )}
          {current.lat != null && !current.lon != null && (
            <MapContainer
              center={[current.lat, current.lon]}
              zoom={13}
              style={{ height: "50vh", width: "80%" }}
            >
              <TileLayer
                attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
              />
              <Marker position={[current.lat, current.lon]} icon={currentIcon}>
                <Popup>
                  <img src={current.thumbnail} alt="..." />
                  <p />
                  <div>{current.reported_at}</div>
                  <p />
                  <a href={current.origin}>Source</a>
                </Popup>
              </Marker>
              {similarLost != null &&
                !similarLost.empty &&
                similarLost.map((item) => (
                  <Marker position={[item.lat, item.lon]} icon={lostIcon}>
                    <Popup>
                      <img src={item.thumbnail} alt="..." />
                      <p />
                      {/* <div>{item.reported_at}</div>
                      <p />
                      <a href={item.origin}>Source</a> */}
                    </Popup>
                  </Marker>
                ))}
              {similarFound != null &&
                !similarFound.empty &&
                similarFound.map((item) => (
                  <Marker position={[item.lat, item.lon]} icon={detectedIcon}>
                    <Popup>
                      <img src={item.thumbnail} alt="..." />
                      <p />
                      {/* <div>{item.reported_at}</div>
                      <p />
                      <a href={item.origin}>Source</a> */}
                    </Popup>
                  </Marker>
                ))}
            </MapContainer>
          )}
          ;
          <div className="mb-3">
            <label for="source" className="form-label">
              Comment
            </label>
            <textarea
              className="form-control"
              id="comment"
              name="data"
              value={current.data}
              rows="10"
              onChange={(e) => setCurrent({ ...current, data: e.target.value })}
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
              value={current.lat}
              onChange={(e) => setCurrent({ ...current, lat: e.target.value })}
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
              value={current.lon}
              onChange={(e) => setCurrent({ ...current, lon: e.target.value })}
            />
          </div>
          <div className="mb-3">
            <label for="status" className="form-label">
              Status
            </label>
            <Select
              id="status"
              name="status"
              placeholder="Select Status"
              options={optionsEdit}
              value={current.statusItem}
              onChange={(selectedOption) =>
                setCurrent({
                  ...current,
                  statusItem: selectedOption,
                  status: selectedOption.value,
                })
              }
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
              value={current.origin}
              onChange={(e) =>
                setCurrent({ ...current, origin: e.target.value })
              }
            />
          </div>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="danger" onClick={handleDelete}>
            Delete
          </Button>
          <Button variant="primary" onClick={handleSave}>
            Save Changes
          </Button>
        </Modal.Footer>
      </Modal>

      <DatePicker
        selected={startDate}
        dateFormat="yyyy-MM-dd H:mm"
        timeFormat="H:mm"
        className="datepicker"
        showTimeSelect
        onChange={(date) => {
          setStartDate(date);
        }} />

      <Select
        id="status"
        name="status"
        placeholder="Select Status"
        options={options}
        value={status}
        onChange={(selectedOption) => setStatus(selectedOption)} />

      {page != null && !page.empty && (
        <div className="row row-cols-1 row-cols-md-3 g-4 cardList">
          {page["content"].map((item) => (
            <div className="col" key={item.id}>
              <div className="card">
                <button
                  onClick={() => handleOpen(item)}
                  type="button"
                  className="btn btn-transparent"
                  data-bs-toggle="modal"
                  data-bs-target="#detailsModal">
                  <div
                    className="cardImage"
                    style={{ backgroundImage: `url(${item.thumbnail})` }}></div>
                </button>
                <div className="card-body">
                  <h5 className="card-title">{item.status}</h5>
                  <a className="cardLink" href={item.origin}>{item.origin}</a>
                  <p
                    className="card-text text-truncate">
                    {item.data}
                  </p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
      <ReactPaginate
        onPageChange={handlePageClick}
        pageRangeDisplayed={5}
        pageCount={page.total_pages}
        previousLabel="< previous"
        breakLabel="..."
        nextLabel="next >"
        renderOnZeroPageCount={null}
        pageClassName="page-item"
        pageLinkClassName="page-link"
        previousClassName="page-item"
        previousLinkClassName="page-link"
        nextClassName="page-item"
        nextLinkClassName="page-link"
        breakClassName="page-item"
        breakLinkClassName="page-link"
        containerClassName="pagination"
        activeClassName="active"
      />
    </div>
  );
};

export default GetList;
