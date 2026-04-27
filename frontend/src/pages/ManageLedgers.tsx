import { useEffect, useState } from "react";
import API from "../api/api";

interface Ledger {
  id: number;
  name: string;
  type: string;
  openingBalance: number;
}

const ManageLedgers = () => {

  const [ledgers, setLedgers] = useState<Ledger[]>([]);
  const [filtered, setFiltered] = useState<Ledger[]>([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);

  // 🔹 Load Ledgers
  const loadLedgers = async () => {
    try {
      setLoading(true);
      const res = await API.get("/ledgers/1");
      setLedgers(res.data);
      setFiltered(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadLedgers();
  }, []);

  // 🔹 Search Filter
  useEffect(() => {
    const result = ledgers.filter(l =>
      l.name.toLowerCase().includes(search.toLowerCase())
    );
    setFiltered(result);
  }, [search, ledgers]);

  // 🔹 Delete Ledger
  const deleteLedger = async (id: number) => {
    if (!confirm("Delete this ledger?")) return;

    try {
      await API.delete(`/ledgers/${id}`);

      // ✅ Instant UI update
      setLedgers(prev => prev.filter(l => l.id !== id));

    } catch (err) {
      console.error(err);
      alert("Cannot delete ledger (used in vouchers)");
    }
  };

  return (
    <div className="p-6">

      <h1 className="text-2xl font-bold mb-6">Manage Ledgers</h1>

      {/* 🔍 Search */}
      <input
        type="text"
        placeholder="Search ledger..."
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        className="border p-2 mb-4 w-full md:w-1/3"
      />

      {/* 📊 Table */}
      <div className="bg-white shadow rounded overflow-x-auto">

        <table className="w-full text-left border-collapse">

          <thead className="bg-gray-100">
            <tr>
              <th className="p-3 border">Name</th>
              <th className="p-3 border">Type</th>
              <th className="p-3 border">Opening Balance</th>
              <th className="p-3 border text-center">Actions</th>
            </tr>
          </thead>

          <tbody>

            {loading ? (
              <tr>
                <td colSpan={4} className="text-center p-4">
                  Loading...
                </td>
              </tr>
            ) : filtered.length === 0 ? (
              <tr>
                <td colSpan={4} className="text-center p-4 text-gray-500">
                  No ledgers found
                </td>
              </tr>
            ) : (
              filtered.map((ledger) => (
                <tr key={ledger.id} className="hover:bg-gray-50">
                  <td className="p-3 border">{ledger.name}</td>
                  <td className="p-3 border">{ledger.type}</td>
                  <td className="p-3 border">
                    ₹ {ledger.openingBalance?.toFixed(2)}
                  </td>

                  <td className="p-3 border text-center space-x-2">

                    {/* ✏️ Edit (Next Step) */}
                    <button
                      className="bg-yellow-500 text-white px-3 py-1 rounded"
                    >
                      Edit
                    </button>

                    {/* 🗑 Delete */}
                    <button
                      onClick={() => deleteLedger(ledger.id)}
                      className="bg-red-600 text-white px-3 py-1 rounded"
                    >
                      Delete
                    </button>

                  </td>
                </tr>
              ))
            )}

          </tbody>
        </table>

      </div>

    </div>
  );
};

export default ManageLedgers;