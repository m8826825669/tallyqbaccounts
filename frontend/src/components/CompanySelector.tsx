import { useEffect, useState } from "react";
import axios from "axios";
import { useCompany } from "../context/CompanyContext";

export default function CompanySelector() {
  const { company, setCompany } = useCompany();
  const [companies, setCompanies] = useState([]);

  useEffect(() => {
    axios.get("http://localhost:9090/api/v1/companies")
      .then(res => setCompanies(res.data));
  }, []);

  return (
    <select
      value={company?.id || ""}
      onChange={(e) => {
        const selected = companies.find((c: any) => c.id === e.target.value);
        setCompany(selected);
      }}
    >
      <option value="">Select Company</option>
      {companies.map((c: any) => (
        <option key={c.id} value={c.id}>
          {c.name}
        </option>
      ))}
    </select>
  );
}