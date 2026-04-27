import React, { useEffect, useState } from "react";
import API from "../api/api";
//import { useCompany } from "../context/CompanyContext";

interface Ledger {
  id: number;
  name: string;
}

interface VoucherLine {
  ledgerId: string | number;
  debitAmount: number;
  creditAmount: number;
}
const VoucherForm: React.FC = () => {

  const [voucherType, setVoucherType] = useState("JOURNAL");
  const [ledgers, setLedgers] = useState<Ledger[]>([]);
  const [lines, setLines] = useState<VoucherLine[]>([
  { ledgerId: "", debitAmount: 0, creditAmount: 0 }
]);
  const today = new Date().toISOString().split("T")[0];
  //const { company } = useCompany();

  const [form, setForm] = useState({
    companyId: 1,
    voucherDate: today,
    voucherType: voucherType,
    referenceNo: "",
    narration: ""
  });

  useEffect(() => {
    API.get(`/ledgers/${form.companyId}`)
      .then(res => setLedgers(res.data))
      .catch(err => console.error(err));
  }, []);

  const handleLineChange = (index: number, field: keyof VoucherLine, value: string | number) => {
    const newLines = [...lines];
    newLines[index][field] = value as never;
    setLines(newLines);
  };

  const addLine = () => {
    setLines([...lines, { ledgerId: "", debitAmount: 0, creditAmount: 0 }]);
  };

  const submitVoucher = async () => {

    const payload = {
      ...form,
      lines: lines.map(line => ({
        ledger: { id: line.ledgerId },
        debitAmount: Number(line.debitAmount),
        creditAmount: Number(line.creditAmount)
      }))
    };

    try {
      await API.post("/vouchers", payload);
      alert("Voucher Saved Successfully!");
    } catch (err) {
      const error = err as { response?: { data?: { message?: string } } };
      alert(error.response?.data?.message || "Error saving voucher");
    }
  };

  return (
    <div className="p-8">
      <h1 className="text-2xl font-bold mb-4">Create Voucher</h1>
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
            <input
              type="date"
              className="border p-2 mr-4"
              value={form.voucherDate}
              onChange={e => setForm({ ...form, voucherDate: e.target.value })}
            />
      </div>
      <div>
        <label className="block text-sm mb-1">Voucher Type</label>
          <select
            value={voucherType}
            onChange={(e) => setVoucherType(e.target.value)}
            className="border p-2 mr-4"
          >
          <option value="JOURNAL">Journal</option>
          <option value="PAYMENT">Payment</option>
          <option value="RECEIPT">Receipt</option>
          <option value="SALES">Sales</option>
          <option value="PURCHASE">Purchase</option>
        </select>
      </div>
      <div>
      <input
        placeholder="Reference No"
        className="border p-2 mr-4"
        onChange={e => setForm({ ...form, referenceNo: e.target.value })}
      />
      </div>
      <div>
      <input
        placeholder="Narration"
        className="border p-2 mr-4"
        onChange={e => setForm({ ...form, narration: e.target.value })}
      />
      </div>
      <div className="mt-6">
        {lines.map((line, index) => (
          <div key={index} className="flex gap-4 mb-2">

            <select
              className="border p-2"
              value={line.ledgerId}
              onChange={e => handleLineChange(index, "ledgerId", e.target.value)}
            >
              <option value="">Select Ledger</option>
              {ledgers.map(l => (
                <option key={l.id} value={l.id}>
                  {l.name}
                </option>
              ))}
            </select>

            <input
              type="number"
              placeholder="Debit"
              className="border p-2"
              onChange={e => handleLineChange(index, "debitAmount", e.target.value)}
            />

            <input
              type="number"
              placeholder="Credit"
              className="border p-2"
              onChange={e => handleLineChange(index, "creditAmount", e.target.value)}
            />
          </div>
        ))}

        <button
          onClick={addLine}
          className="bg-blue-500 text-white px-4 py-2 mt-2"
        >
          Add Line
        </button>
      </div>

      <button
        onClick={submitVoucher}
        className="bg-green-600 text-white px-6 py-3 mt-6"
      >
        Save Voucher
      </button>
    </div>
  );
};

export default VoucherForm;