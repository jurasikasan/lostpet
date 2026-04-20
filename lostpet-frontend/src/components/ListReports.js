import React, { useEffect, useState } from "react";
import ReactPaginate from "react-paginate";
import { Modal } from "react-bootstrap";
import Button from "react-bootstrap/Button";
import Carousel from "react-bootstrap/Carousel";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";
import Select from "react-select";
import {
  detectedDeleteApiCall,
  detectedEditApiCall,
  detectedImagesListApiCall,
  detectedListApiCall,
  detectedDetailstApiCall,
  // lostImagesListApiCall,
} from "./ApiCalls";

const GetList = () => {
  const [page, setPage] = useState({ page: 0, size: 12, empty: true });
  const [current, setCurrent] = useState({});
  const [images, setImages] = useState([]);
  const [similarLost, setSimilarLost] = useState([]);
  const [similarFound, setSimilarFound] = useState([]);
  const [show, setShow] = useState(false);
  const [startDate, setStartDate] = useState(
    new Date(new Date().getTime() - 20 * 24 * 60 * 60 * 1000),
  );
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
      const res = await detectedEditApiCall(current);
    } catch (err) { }
    setShow(false);
    getPage();
  };

  const handleDelete = async () => {
    try {
      const res = await detectedDeleteApiCall(current.id);
    } catch (err) { }
    setShow(false);
    getPage();
  };

  const handleOpen = (item) => {
    setCurrent({});
    setImages([]);
    setSimilarLost([]);
    setSimilarFound([]);
    detectedDetailstApiCall(item.id)
      .then((response) => {
        setCurrent(response.data);
        setSimilarLost(response.data.suggestions_lost);
        setSimilarFound(response.data.suggestions_found);
      })
      .catch((error) => console.error("Error fetching data:", error));
    detectedImagesListApiCall(item.id)
      .then((response) => setImages(response.data))
      .catch((error) => console.error("Error fetching data:", error));
    setShow(true);
  };

  const getPage = () => {
    detectedListApiCall({
      page: page["page"],
      size: page["size"],
      dateFrom: startDate,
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
  }, [startDate]);

  const dateTimeFormat = (insert) => {
    var date = new Date(insert);
    const monthNames = ["January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
    ];
    return `${date.getDate()} ${monthNames[date.getMonth()]} ${date.getFullYear()} at ${date.getHours()}:${date.getMinutes()} `
  };

  return (
    <div className="container">
      <Modal
        show={show}
        onHide={handleClose}
        size="lg"
        aria-labelledby="contained-modal-title-vcenter"
        centered
        fullscreen>
        <Modal.Header closeButton>
          <Modal.Title>{current.id}</Modal.Title>
        </Modal.Header>
        <Modal.Body scrollable="false">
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
          {current && similarLost && (
            <>
              <h1>Suggestions Lost</h1>
              <div className="row row-cols-1 row-cols-md-5 g-4">
                {similarLost.map((item) => (
                  <div className="col" key={item.id}>
                    <div className="card" style={{ width: "18rem" }}>
                      <img
                        src={item.thumbnail}
                        className="card-img-top img-thumbnail"
                        alt="..."
                      />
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

          {current && similarFound && (
            <>
              <h1>Suggestions Found</h1>
              <div className="row row-cols-1 row-cols-md-5 g-4">
                {similarFound.map((item) => (
                  <div className="col" key={item.id}>
                    <div className="card" style={{ width: "18rem" }}>
                      <img
                        src={item.thumbnail}
                        className="card-img-top img-thumbnail"
                        alt="..."
                      />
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
          <Button variant="secondary" onClick={handleClose}>
            Close
          </Button>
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
                  <p className="card-text cardDate"><b>Noticed</b> {dateTimeFormat(item.created_at)}</p>
                  <div className="cardCoords">
                    {item.lat &&
                      <p className="card-text"><b>Lat:</b> {item.lat.toFixed(6)}</p>
                    }
                    {item.lon &&
                      <p className="card-text"><b>Lon:</b> {item.lon.toFixed(6)}</p>
                    }
                  </div>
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
