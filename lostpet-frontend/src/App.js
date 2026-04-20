import React, { useState } from "react";
import './App.css';
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faRightFromBracket } from "@fortawesome/free-solid-svg-icons";
import CreateRequest from "./components/CreateRequest";
import CreateReport from "./components/CreateReport";
import ListRequests from "./components/ListRequests";
import ListReports from "./components/ListReports";
import WebcamCapture from "./components/WebcamCapture";
import Map from "./components/Map";
import { loginApiCall, signUpApiCall } from "./components/ApiCalls";

const App = () => {
  const [auth, setAuth] = useState(null);
  let token = localStorage.getItem("token");
  let userJson = localStorage.getItem("user");
  let user = userJson ? JSON.parse(userJson) : null;
  const [view, setView] = useState(token ? "camera" : "login");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [message, setMessage] = useState("");
  // const [user, setUser] = useState(null);

  const login = async () => {
    try {
      const res = await loginApiCall({
        username: username,
        password: password,
      });
      // setUser(res.data);
      setAuth({ username, token });
      setView("camera");
    } catch (error) {
      localStorage.removeItem("token");
      setMessage("Invalid credentials or error occurred");
    }
  };

  const signUp = async (e) => {
    e.preventDefault();
    if (password !== confirmPassword) {
      setMessage("Password and Confirm Password doesn't match");
      return;
    }
    try {
      const res = await signUpApiCall({
        username: username,
        password: password,
      });

      setAuth({ username, token });
      setView("camera");
      setMessage(`Welcome, ${res.data.username || username}!`);
    } catch (err) {
      setMessage("Username already exists or error occurred");
    }
  };

  const logout = () => {
    setAuth(null);
    setUsername("");
    setPassword("");
    setConfirmPassword("");
    setView("login");
    setMessage("");
    localStorage.clear();
  };

  return (
    <div className="mainContent">
      {view === "login" && (
        <div className="content loginView">
          <div className="header">
            <div className="logoline">
              <div className="logo">LOST<i>PET</i><div className="logoImg"></div></div>
            </div>
          </div>
          <div className="loginForm">
            <div className="mb-3">
              <label for="inputUsername" className="form-label">
                Email
              </label>
              <input
                type="email"
                className="form-control"
                id="inputUsername"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>
            <div className="mb-3">
              <label for="inputPassword1" className="form-label">
                Password
              </label>
              <input
                type="password"
                className="form-control"
                id="inputPassword1"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
            <button className="btn mainBtn" onClick={login}>
              Login
            </button>
            <button
              className="btn btn-link"
              onClick={() => {
                logout();
                setView("signup");
              }}
            >
              I don't have account, Sign Up
            </button>
            {message && <p style={{ color: "red" }}>{message}</p>}
          </div>
        </div>
      )}

      {view === "signup" && (
        <div className="content loginView">
          <div className="header">
            <div className="logoline">
              <div className="logo">LOST<i>PET</i><div className="logoImg"></div></div>
            </div>
          </div>
          <div className="loginForm">
            <div className="mb-3">
              <label for="inputUsername" className="form-label">
                Email
              </label>
              <input
                type="email"
                className="form-control"
                id="inputUsername"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>
            <div className="mb-3">
              <label for="inputPassword" className="form-label">
                Password
              </label>
              <input
                type="password"
                className="form-control"
                id="inputPassword"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
            <div className="mb-3">
              <label for="inputConfirmPassword" className="form-label">
                Confirm Password
              </label>
              <input
                type="password"
                className="form-control"
                id="inputConfirmPassword"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
              />
            </div>
            <button className="btn mainBtn" onClick={signUp}>
              Create Account
            </button>
            <button
              className="btn btn-link"
              onClick={() => {
                logout();
                setView("login");
              }}
            >
              Already have an account, Log In
            </button>
            {message && <p style={{ color: "red" }}>{message}</p>}
          </div>
        </div>
      )}

      {view !== "login" && view !== "signup" && (
        <div className="content">
          <div className="header">
            <div className="logoline">
              <div className="logo">LOST<i>PET</i><div className="logoImg"></div></div>
              <div className="userName">{user ? user.username : ""}</div>
              <button className="btn logoutBtn" onClick={logout}>
                <FontAwesomeIcon icon={faRightFromBracket} />
              </button>
            </div>
            <div className="menu">
              {user &&
                user.roles &&
                (user.roles.includes("ROLE_STUFF") ||
                  user.roles.includes("ROLE_ADMIN")) && (
                  <div className="stuffMenu">
                    <button className="btn btn-primary" onClick={() => setView("map")}>
                      Map
                    </button>
                    <button
                      className="btn btn-primary"
                      onClick={() => setView("create_request")}>
                      Create Lost
                    </button>
                    <button className="btn btn-primary" onClick={() => setView("lost")}>
                      See Lost
                    </button>
                    <button
                      className="btn btn-primary"
                      onClick={() => setView("detected")}>
                      See Detected
                    </button>
                  </div>
                )
              }
              <div className="generalMenu">
                <button
                  className="btn btn-primary"
                  onClick={() => setView("create_report")}>
                  Create Detected
                </button>
                <button className="btn btn-primary" onClick={() => setView("camera")}>
                  Make Photo
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
      {view === "map" && (
        <div className="container">
          <Map />
        </div>
      )}
      {view === "lost" && (
        <div className="container">
          <h2 className="pageTitle">Lost</h2>
          <ListRequests />
        </div>
      )}
      {view === "detected" && (
        <div className="container">
          <h2 className="pageTitle">Detected</h2>
          <ListReports />
        </div>
      )}
      {view === "create_request" && (
        <>
          <CreateRequest />
        </>
      )}
      {view === "create_report" && (
        <>
          <CreateReport />
        </>
      )}
      {view === "camera" && (
        <>
          <WebcamCapture />
        </>
      )}
    </div>
  );
};

export default App;
