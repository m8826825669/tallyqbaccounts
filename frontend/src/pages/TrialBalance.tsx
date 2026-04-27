import { useEffect, useState } from "react";
import API from "../api/api";

const TrialBalance = () => {
const today = new Date();
const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1)
  .toISOString().split("T")[0];
const todayStr = today.toISOString().split("T")[0];

const [fromDate, setFromDate] = useState(firstDayOfMonth);
const [toDate, setToDate] = useState(todayStr);
  const [data, setData] = useState<any[]>([]);

    const loadData = () => {
  API.get(`/reports/trial-balance/1`, {
    params: { fromDate, toDate }
  }).then(res => setData(res.data));
};
  useEffect(() => {
    loadData();
  }, []);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Trial Balance</h1>

      <table className="w-full bg-white shadow rounded">
        <thead className="bg-gray-200">
          <tr>
            <th className="p-2 text-left">Ledger</th>
            <th className="p-2 text-right">Debit</th>
            <th className="p-2 text-right">Credit</th>
          </tr>
        </thead>

        <tbody>
          {data.map((row, index) => (
            <tr key={index} className="border-t">
              <td className="p-2">{row.ledgerName}</td>
              <td className="p-2 text-right">
                {row.debit ? row.debit.toFixed(2) : ""}
              </td>
              <td className="p-2 text-right">
                {row.credit ? row.credit.toFixed(2) : ""}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default TrialBalance;