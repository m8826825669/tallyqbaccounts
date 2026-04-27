import {useEffect, useState } from "react";
import Card from "../components/Card";
import API from "../api/api";

const Dashboard = () => {
   const [data, setData] = useState({
        revenue: 500000,
        expense: 300000,
        cash: 200000,
        profit: 200000
   });
    
const today = new Date().toISOString().split("T")[0];

const [fromDate, setFromDate] = useState(today);
const [toDate, setToDate] = useState(today);
    
    const loadData = () => {
        API.get(`/reports/dashboard/1`, {
            params: {
                fromDate: fromDate || today,
                toDate: toDate || today
            }
        });
    }      
    useEffect(() => {
        loadData();
    }, []);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Dashboard</h1>

      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">



  <Card title="Revenue" value={data.revenue} />
  <Card title="Expense" value={data.expense} />
  <Card title="Cash Balance" value={data.cash} />
  <Card title="Net Profit" value={data.profit} />
      </div>
    </div>
  );
}

export default Dashboard;