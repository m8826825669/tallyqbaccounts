import { useEffect, useState } from "react";
import API from "../api/api";

interface LedgerItem {
  ledgerName: string;
  amount: number;
}

interface BalanceSheetData {
  assets: LedgerItem[];
  liabilities: LedgerItem[];
  equity: LedgerItem[];
  totalAssets: number;
  totalLiabilities: number;
  totalEquity: number;
}

const BalanceSheet = () => {

  const today = new Date().toISOString().split("T")[0];

  const [asOnDate, setAsOnDate] = useState(today);
  const [data, setData] = useState<BalanceSheetData | null>(null);
  const [loading, setLoading] = useState(false);

  const loadData = () => {
    setLoading(true);
    API.get(`/reports/balance-sheet/1`, {
      params: { asOnDate }
    })
      .then(res => setData(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
  }, []);

  const setFinancialYear = () => {
    const todayDate = new Date();
    const year =
      todayDate.getMonth() < 3
        ? todayDate.getFullYear() - 1
        : todayDate.getFullYear();

    setAsOnDate(`${year + 1}-03-31`);
  };

  if (loading) return <div className="p-6">Loading...</div>;
  if (!data) return <div className="p-6">No data available</div>;

  const rightSideTotal =
    (data.totalLiabilities || 0) + (data.totalEquity || 0);

  const isBalanced =
    Number(data.totalAssets.toFixed(2)) ===
    Number(rightSideTotal.toFixed(2));

  return (
    <div className="p-6">

      <h1 className="text-2xl font-bold mb-6">Balance Sheet</h1>

      {/* Date Filter */}
      <div className="bg-white p-4 shadow rounded mb-6 flex gap-4 items-end">

        <div>
          <label className="block text-sm font-medium">As On Date</label>
          <input
            type="date"
            value={asOnDate}
            onChange={(e) => setAsOnDate(e.target.value)}
            className="border p-2 rounded"
          />
        </div>

        <button
          onClick={loadData}
          className="bg-blue-600 text-white px-4 py-2 rounded"
        >
          Apply
        </button>

        <button
          onClick={() => {
            setFinancialYear();
            setTimeout(loadData, 100);
          }}
          className="bg-gray-600 text-white px-4 py-2 rounded"
        >
          Financial Year End
        </button>

      </div>

      {/* Balance Sheet Layout */}
      <div className="grid grid-cols-2 gap-8">

        {/* Assets */}
        <div className="bg-white shadow rounded p-6">

          <h2 className="text-lg font-semibold mb-4 border-b pb-2">
            Assets
          </h2>

          {data.assets.map((item, index) => (
            <div
              key={index}
              className="flex justify-between border-b py-2 text-sm"
            >
              <span>{item.ledgerName}</span>
              <span>₹ {item.amount.toFixed(2)}</span>
            </div>
          ))}

          <div className="flex justify-between font-bold mt-4 border-t pt-3">
            <span>Total Assets</span>
            <span>₹ {data.totalAssets.toFixed(2)}</span>
          </div>

        </div>

        {/* Liabilities + Equity */}
        <div className="bg-white shadow rounded p-6">

          <h2 className="text-lg font-semibold mb-4 border-b pb-2">
            Liabilities
          </h2>

          {data.liabilities.map((item, index) => (
            <div
              key={index}
              className="flex justify-between border-b py-2 text-sm"
            >
              <span>{item.ledgerName}</span>
              <span>₹ {item.amount.toFixed(2)}</span>
            </div>
          ))}

          <div className="flex justify-between font-bold mt-3 border-t pt-3">
            <span>Total Liabilities</span>
            <span>₹ {data.totalLiabilities.toFixed(2)}</span>
          </div>

          <h2 className="text-lg font-semibold mt-6 mb-4 border-b pb-2">
            Equity
          </h2>

          {data.equity.map((item, index) => (
            <div
              key={index}
              className="flex justify-between border-b py-2 text-sm"
            >
              <span>{item.ledgerName}</span>
              <span>₹ {item.amount.toFixed(2)}</span>
            </div>
          ))}

          <div className="flex justify-between font-bold mt-3 border-t pt-3">
            <span>Total Equity</span>
            <span>₹ {data.totalEquity.toFixed(2)}</span>
          </div>

          <div className="flex justify-between text-lg font-bold mt-6 border-t pt-4">
            <span>Liabilities + Equity</span>
            <span>₹ {rightSideTotal.toFixed(2)}</span>
          </div>

        </div>
      </div>

      {/* Balance Status */}
      <div className="mt-6 p-4 rounded text-center font-semibold">
        {isBalanced ? (
          <span className="text-green-600">
            ✔ Balance Sheet is Balanced
          </span>
        ) : (
          <span className="text-red-600">
            ❌ Balance Sheet Not Balanced
          </span>
        )}
      </div>

    </div>
  );
};

export default BalanceSheet;