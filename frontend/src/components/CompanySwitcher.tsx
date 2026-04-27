import React, { useEffect, useState } from "react";
import API from "../api/api";

interface Company { id: number; name: string; }

const CompanySwitcher = () => {

  const [companies, setCompanies] = useState<Company[]>([]);
  const [selected, setSelected] = useState(
    localStorage.getItem("companyId") || ""
  );

  useEffect(() => {
    API.get("/companies")
      .then(res => setCompanies(res.data));
  }, []);

  const handleChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const id = e.target.value;
    setSelected(id);
    localStorage.setItem("companyId", id);
    window.location.reload();
  };

  return (
    <select
      value={selected}
      onChange={handleChange}
      className="border p-1 rounded"
    >
      {companies.map((c) => (
        <option key={c.id} value={c.id}>
          {c.name}
        </option>
      ))}
    </select>
  );
};

export default CompanySwitcher;