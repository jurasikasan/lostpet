import axios from "axios";

const apiBaseURL = process.env.REACT_APP_API_URL || "http://localhost:8080";

const axiosInstance = axios.create({
  baseURL: apiBaseURL,
  headers: {
    "Content-Type": "application/json",
  },
});

export const signUpApiCall = async (data) => {
  const res = await axiosInstance.post(`/users`, {
    email: data.username,
    password: data.password,
  });
  const token = btoa(`${data.username}:${data.password}`);
  localStorage.setItem("token", token);
  await getUserData();
  return res;
};

export const loginApiCall = async (data) => {
  const token = btoa(`${data.username}:${data.password}`);
  localStorage.setItem("token", token);
  return await getUserData();
};

export const getUserData = async () => {
  const resp = await axiosInstance.get(`/users/me`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
  const user = resp.data;
  localStorage.setItem("user", JSON.stringify(user));
  return user;
};

// LOST
export const lostCreateApiCall = async (data) => {
  const dataToSend = {
    ...data,
  };
  if (data.reported_at) {
    dataToSend["reported_at"] = data.reported_at.toISOString();
  }
  return await axiosInstance.post(`/requests`, dataToSend, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const lostEditApiCall = async (data) => {
  const dataToSend = {
    ...data,
  };
  if (data.reported_at) {
    dataToSend["reported_at"] = data.reported_at.toISOString();
  }
  return await axiosInstance.put(`/requests/${data.id}`, dataToSend, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const lostDeleteApiCall = async (id) => {
  return await axiosInstance.delete(`/requests/${id}`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const lostListApiCall = async (filters) => {
  const dataToSend = {
    ...filters,
    page: filters.page,
    size: filters.size,
  };
  if (filters.dateFrom) {
    dataToSend["date_from"] = filters.dateFrom.toISOString();
  }
  if (filters.status === "ALL") {
    dataToSend["status"] = null;
  }
  return await axiosInstance.get(`/requests`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
    params: dataToSend,
  });
};
export const lostImageCreateApiCall = async (id, file) => {
  const fileData = new FormData();
  fileData.append("file", file);
  console.log(file);

  return await axiosInstance.post(`/requests/${id}/images`, fileData, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
      "Content-Type": "multipart",
    },
  });
};
export const lostImagesListApiCall = async (id) => {
  return await axiosInstance.get(`/requests/${id}/images`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};

// DETECTED
export const detectedCreateApiCall = async (data) => {
  const dataToSend = {
    ...data,
  };
  if (data.reported_at) {
    dataToSend["reported_at"] = data.reported_at.toISOString();
  }
  return await axiosInstance.post(`/reports`, dataToSend, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const detectedEditApiCall = async (data) => {
  const dataToSend = {
    ...data,
  };
  if (data.reported_at) {
    dataToSend["reported_at"] = data.reported_at.toISOString();
  }
  return await axiosInstance.put(`/reports/${data.id}`, dataToSend, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const detectedDeleteApiCall = async (id) => {
  return await axiosInstance.delete(`/reports/${id}`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const detectedListApiCall = async (filters) => {
  const dataToSend = {
    ...filters,
    page: filters.page,
    size: filters.size,
  };
  if (filters.dateFrom) {
    dataToSend["date_from"] = filters.dateFrom.toISOString();
  }
  return await axiosInstance.get(`/reports`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
    params: dataToSend,
  });
};
export const detectedDetailstApiCall = async (id) => {
  return await axiosInstance.get(`/reports/${id}`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const lostDetailstApiCall = async (id) => {
  return await axiosInstance.get(`/requests/${id}`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
export const detectedImageCreateApiCall = async (id, file) => {
  const fileData = new FormData();
  fileData.append("file", file);
  console.log(file);

  return await axiosInstance.post(`/reports/${id}/images`, fileData, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
      "Content-Type": "multipart",
    },
  });
};
export const detectedImagesListApiCall = async (id) => {
  return await axiosInstance.get(`/reports/${id}/images`, {
    headers: {
      Authorization: `Basic ${localStorage.getItem("token")}`,
    },
  });
};
