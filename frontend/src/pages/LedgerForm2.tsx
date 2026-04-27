import React, { useEffect, useState } from "react";
import API from "../api/api";
import { useNavigate } from "react-router-dom";

const LedgerForm = () => {

    const [name, setName] = useState("");
    const [type, setType] = useState("ASSET");
    const [parentId, setParentId] = useState("");
    const [openingBalance, setOpeningBalance] = useState(0);
    const [isDebit, setIsDebit] = useState(true);
    const [gstApplicable, setGstApplicable] = useState(false);
  
    const navigate = useNavigate();
  
   const resetForm = () => {
      setName("");
      setType("ASSET");
      setParentId("");
      setOpeningBalance(0);
      setIsDebit(true);
      setGstApplicable(false);
    };
  const [form, setForm] = useState({
    companyId: 1,
    name: "",
    type: "ASSET",
    parentId: null as number | null,
    openingBalance: 0,
    isDebit: true,
    gstApplicable: false,
    gstNumber: ""
  });

  interface LedgerOption { id: number; name: string; }
  const [ledgers, setLedgers] = useState<LedgerOption[]>([]);
  const [loading, setLoading] = useState(false);

const loadLedgers = () => {
    API.get(`/ledgers/1`)
      .then(res => setLedgers(res.data))
      .catch(err => console.error(err));
    }      
  useEffect(() => {
    loadLedgers();
  }, []);

  const handleSubmit = async () => {
    e.preventDefault();
    setLoading(true);

    try {
        const res = await API.post("/ledgers", form);
        alert("Ledger created successfully");
        setLedgers(prev => [...prev, res.data]);
        resetForm();
        //navigate("/ledgers");
    } catch (error) {
      console.error(error);
      alert("Error creating ledger");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-6 max-w-3xl">

      <h1 className="text-2xl font-bold mb-6">Create Ledger</h1>

      <form onSubmit={handleSubmit} className="bg-white shadow rounded p-6 space-y-5">

        {/* Ledger Name */}
        <div>
          <label className="block text-sm font-medium mb-1">Ledger Name</label>
          <input
            type="text"
            required
            value={form.name}
            onChange={e => setForm({ ...form, name: e.target.value })}
            className="w-full border p-2 rounded"
          />
        </div>

        {/* Ledger Type */}
        <div>
          <label className="block text-sm font-medium mb-1">Ledger Type</label>
          <select
            value={form.type}
            onChange={e => setForm({ ...form, type: e.target.value })}
            className="w-full border p-2 rounded"
          >
            <option value="ASSET">Asset</option>
            <option value="LIABILITY">Liability</option>
            <option value="EQUITY">Equity</option>
            <option value="REVENUE">Revenue</option>
            <option value="EXPENSE">Expense</option>
          </select>
        </div>

        {/* Parent Ledger */}
        <div>
          <label className="block text-sm font-medium mb-1">Parent Ledger</label>
          <select
            value={form.parentId || ""}
            onChange={e =>
              setForm({
                ...form,
                parentId: e.target.value ? Number(e.target.value) : null
              })
            }
            className="w-full border p-2 rounded"
          >
            <option value="">None</option>
            {ledgers.map((ledger) => (
              <option key={ledger.id} value={ledger.id}>
                {ledger.name}
              </option>
            ))}
          </select>
        </div>

        {/* Opening Balance */}
        <div>
          <label className="block text-sm font-medium mb-1">
            Opening Balance
          </label>
          <input
            type="number"
            step="0.01"
            value={form.openingBalance}
            onChange={e =>
              setForm({
                ...form,
                openingBalance: Number(e.target.value)
              })
            }
            className="w-full border p-2 rounded"
          />
        </div>

        {/* Debit / Credit Nature */}
        <div>
          <label className="block text-sm font-medium mb-2">
            Normal Balance Side
          </label>

          <div className="flex gap-6">
            <label className="flex items-center gap-2">
              <input
                type="radio"
                checked={form.isDebit}
                onChange={() => setForm({ ...form, isDebit: true })}
              />
              Debit
            </label>

            <label className="flex items-center gap-2">
              <input
                type="radio"
                checked={!form.isDebit}
                onChange={() => setForm({ ...form, isDebit: false })}
              />
              Credit
            </label>
          </div>
        </div>

        {/* GST Toggle */}
        <div>
          <label className="flex items-center gap-3">
            <input
              type="checkbox"
              checked={form.gstApplicable}
              onChange={e =>
                setForm({ ...form, gstApplicable: e.target.checked })
              }
            />
            GST Applicable
          </label>
        </div>

        {/* GST Number */}
        {form.gstApplicable && (
          <div>
            <label className="block text-sm font-medium mb-1">
              GST Number
            </label>
            <input
              type="text"
              value={form.gstNumber}
              onChange={e =>
                setForm({ ...form, gstNumber: e.target.value })
              }
              className="w-full border p-2 rounded"
            />
          </div>
        )}

        {/* Submit */}
        <div>
          <button
            type="submit"
            disabled={loading}
            className="bg-blue-600 text-white px-6 py-2 rounded"
          >
            {loading ? "Saving..." : "Create Ledger"}
          </button>
        </div>

      </form>
    </div>
  );
};

export default LedgerForm;