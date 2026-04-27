import axios from "axios";

const API = axios.create({
    baseURL: "http://localhost:9090/api/v1",
})
API.interceptors.request.use(config => {
    const companyId = localStorage.getItem("companyId");
    if (companyId) {
        config.headers["X-Company-Id"] = companyId;
    }
    return config;
});

export default API;