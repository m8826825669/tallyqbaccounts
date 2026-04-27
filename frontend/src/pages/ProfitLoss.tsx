import { useEffect, useState } from "react";
import API from "../api/api";

const ProfitLoss = () => {

  const today = new Date();
  const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1)
    .toISOString().split("T")[0];
  const todayStr = today.toISOString().split("T")[0];

  const [fromDate, setFromDate] = useState(firstDayOfMonth);
  const [toDate, setToDate] = useState(todayStr);

  const [data, setData] = useState<any>({
    revenue: [],
    expense: [],
    totalRevenue: 0,
    totalExpense: 0,
    netProfit: 0
  });

  const loadData = () => {
    API.get(`/reports/profit-loss/1`, {
      params: { fromDate, toDate }
    })
      .then(res => {
        setData(res.data || {
          revenue: [],
          expense: [],
          totalRevenue: 0,
          totalExpense: 0,
          netProfit: 0
        });
      })
      .catch(err => {
        console.error(err);
      });
  };

  useEffect(() => {
    loadData();
  }, []);

  const setFinancialYear = () => {
    const year = today.getMonth() < 3
      ? today.getFullYear() - 1
      : today.getFullYear();

    setFromDate(`${year}-04-01`);
    setToDate(`${year + 1}-03-31`);

    setTimeout(loadData, 100);
  };

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Profit & Loss Statement</h1>

      {/* Date Filters */}
      <div className="bg-white p-4 shadow rounded mb-6 flex gap-4 items-end flex-wrap">

        <div>
          <label className="block text-sm">From</label>
          <input
            type="date"
            value={fromDate}
            onChange={e => setFromDate(e.target.value)}
            className="border p-2"
          />
        </div>

        <div>
          <label className="block text-sm">To</label>
          <input
            type="date"
            value={toDate}
            onChange={e => setToDate(e.target.value)}
            className="border p-2"
          />
        </div>

        <button
          onClick={loadData}
          className="bg-blue-600 text-white px-4 py-2"
        >
          Apply
        </button>

        <button
          onClick={setFinancialYear}
          className="bg-gray-600 text-white px-4 py-2"
        >
          Financial Year
        </button>

      </div>

      <div className="bg-white p-6 shadow rounded">

        {/* Revenue */}
        <h2 className="text-lg font-semibold mb-3">Revenue</h2>

        {data.revenue.length > 0 ? (
          data.revenue.map((item: any, index: number) => (
            <div key={index} className="flex justify-between border-b py-2">
              <span>{item.ledgerName}</span>
              <span>₹ {item.amount.toFixed(2)}</span>
            </div>
          ))
        ) : (
          <p className="text-gray-500">No revenue data</p>
        )}

        <div className="flex justify-between font-bold mt-2">
          <span>Total Revenue</span>
          <span>₹ {data.totalRevenue.toFixed(2)}</span>
        </div>

        {/* Expenses */}
        <h2 className="text-lg font-semibold mt-6 mb-3">Expenses</h2>

        {data.expense.length > 0 ? (
          data.expense.map((item: any, index: number) => (
            <div key={index} className="flex justify-between border-b py-2">
              <span>{item.ledgerName}</span>
              <span>₹ {item.amount.toFixed(2)}</span>
            </div>
          ))
        ) : (
          <p className="text-gray-500">No expense data</p>
        )}

        <div className="flex justify-between font-bold mt-2">
          <span>Total Expense</span>
          <span>₹ {data.totalExpense.toFixed(2)}</span>
        </div>

        {/* Net Profit */}
        <div className="flex justify-between text-xl font-bold mt-6 border-t pt-4">
          <span>Net Profit</span>
          <span className={data.netProfit >= 0 ? "text-green-600" : "text-red-600"}>
            ₹ {data.netProfit.toFixed(2)}
          </span>
        </div>

      </div>
    </div>
  );
};

export default ProfitLoss;