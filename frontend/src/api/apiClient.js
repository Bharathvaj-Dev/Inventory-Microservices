import axios from "axios";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
  },
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => config,
  (error) => Promise.reject(error)
);

// Response interceptor
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Canceled requests are expected during component cleanup.
    if (error.code === "ERR_CANCELED") {
      return Promise.reject(error);
    }

    if (error.response) {
      // Gateway or service returned an HTTP error.
      console.error(
        "API Error:",
        error.response.status,
        error.response.data
      );
    } else if (error.code === "ECONNABORTED") {
      console.error("API request timed out:", error.config?.url);
    } else if (error.request) {
      // No response received: gateway/network may be unavailable.
      console.error("API server is unreachable:", error.config?.url);
    } else {
      console.error("Request setup failed:", error.message);
    }

    return Promise.reject(error);
  }
);

export default apiClient;
