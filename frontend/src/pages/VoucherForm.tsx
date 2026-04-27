import { useEffect, useRef, useState } from "react";
import API from "../api/api";
import LedgerSearchPopup from "../components/LedgerSearchPopup";

interface Line {
  ledgerId: number | "";
  debit: number | "";
  credit: number | "";
}

const VoucherForm = () => {
  
  const today = new Date().toISOString().split("T")[0];
  const [ledgers, setLedgers] = useState<any[]>([]);
  const [voucherType, setVoucherType] = useState("JOURNAL");
  const [date, setDate] = useState(today);
  const [reference, setReference] = useState("");
  const [narration, setNarration] = useState("");
  const [showPopup, setShowPopup] = useState(false);
  const [activeRow, setActiveRow] = useState<number | null>(null);
  
  
  const getLedgerName = (id: number | "") => {
    return ledgers.find(l => l.id === id)?.name || "";
  };
  const isCashOrBank = (
    ledgerName: string
  ) => {
    return ledgerName.toLowerCase().includes("cash") ||
      ledgerName.toLowerCase().includes("bank");
  };

  const [lines, setLines] = useState<Line[]>([
    { ledgerId: "", debit: "", credit: "" }
  ]);

  const refs = useRef<any[]>([]);

  useEffect(() => {
    API.get("/ledgers/1").then(res => setLedgers(res.data));
  }, []);

//   useEffect(() => {
//   if (lines.length === 1) {
//     addLine();
//   }
// }, [lines]);
  useEffect(() => {

  if (voucherType === "PAYMENT") {
    const cash = ledgers.find(l => isCashOrBank(l.name));

    if (cash) {
      setLines([
        { ledgerId: cash.id, debit: "", credit: "" },
        { ledgerId: "", debit: "", credit: "" }
      ]);
    }
  }

  if (voucherType === "RECEIPT") {
    const cash = ledgers.find(l => isCashOrBank(l.name));

    if (cash) {
      setLines([
        { ledgerId: cash.id, debit: "", credit: "" },
        { ledgerId: "", debit: "", credit: "" }
      ]);
    }
  }

}, [voucherType, ledgers]);
  // 🔹 Update line
  const updateLine = (index: number, field: string, value: any) => {
    const updated = [...lines];

    if (field === "debit") {
      updated[index].debit = value;
      updated[index].credit = "";
    } else if (field === "credit") {
      updated[index].credit = value;
      updated[index].debit = "";
    } else {
      (updated[index] as any)[field] = value;
    }

    setLines(updated);
    setTimeout(autoBalanceLastLine, 50);
  };

  // 🔹 Add new line
  const addLine = () => {
    setLines(prev => [...prev, { ledgerId: "", debit: "", credit: "" }]);
  };

  // 🔹 Enter navigation
  const handleKeyDown = (e: any, nextIndex: number) => {
    if (e.key === "Enter") {
      e.preventDefault();

      if (refs.current[nextIndex]) {
        refs.current[nextIndex].focus();
      } else {
        addLine();
      }
    }
  };

  // 🔹 Totals
  const totalDebit = lines.reduce((sum, l) => sum + (Number(l.debit) || 0), 0);
  const totalCredit = lines.reduce((sum, l) => sum + (Number(l.credit) || 0), 0);

const autoBalanceLastLine = () => {

  if (lines.length < 2) return;

  const updated = [...lines];
  const lastIndex = updated.length - 1;

  const totalDebit = updated.reduce((sum, l) => sum + (Number(l.debit) || 0), 0);
  const totalCredit = updated.reduce((sum, l) => sum + (Number(l.credit) || 0), 0);

  const diff = totalDebit - totalCredit;

  // reset last line
  updated[lastIndex].debit = "";
  updated[lastIndex].credit = "";

  if (diff > 0) {
    // need credit
    updated[lastIndex].credit = diff;
  } else if (diff < 0) {
    // need debit
    updated[lastIndex].debit = Math.abs(diff);
  }

  setLines(updated);
};
  // 🔹 Save
  const saveVoucher = async () => {

    // ✅ Filter valid lines
    const validLines = lines.filter(l => l.ledgerId);

    if (validLines.length < 2) {
      alert("Minimum 2 lines required");
      return;
    }

    // ✅ Validate ledger selection
    for (let line of validLines) {
      if (!line.ledgerId) {
        alert("Select ledger in all rows");
        return;
      }
    }

    // ✅ Validate balance
    if (totalDebit !== totalCredit) {
      alert("Debit and Credit must be equal");
      return;
    }

    const payload = {
      companyId: 1,
      voucherType,
      voucherDate: date,
      referenceNo: reference,
      narration,
      lines: validLines.map(l => ({
        ledgerId: Number(l.ledgerId),
        debitAmount: Number(l.debit) || 0,
        creditAmount: Number(l.credit) || 0
      }))
    };

    console.log("PAYLOAD:", payload);

    try {
      await API.post("/vouchers", payload);

      alert("Voucher Saved ✅");

      // reset
      setLines([{ ledgerId: "", debit: "", credit: "" }]);
      setReference("");
      setNarration("");

    } catch (err) {
      console.error(err);
      alert("Error saving voucher");
    }
  };

  return (
    <div className="p-6">

      <h1 className="text-2xl font-bold mb-4">Create Voucher</h1>

      {/* HEADER */}
      <div className="grid grid-cols-4 gap-4 mb-4">

        <input type="date" value={date} onChange={e => setDate(e.target.value)} />

        <select value={voucherType} onChange={e => setVoucherType(e.target.value)}>
          <option value="JOURNAL">Journal</option>
          <option value="PAYMENT">Payment</option>
          <option value="RECEIPT">Receipt</option>
        </select>

        <input
          placeholder="Reference"
          value={reference}
          onChange={e => setReference(e.target.value)}
        />

        <input
          placeholder="Narration"
          value={narration}
          onChange={e => setNarration(e.target.value)}
        />
      </div>

      {/* TABLE */}
      <table className="w-full border">

        <thead>
          <tr className="bg-gray-100">
            <th>Ledger</th>
            <th>Debit</th>
            <th>Credit</th>
          </tr>
        </thead>

        <tbody>
          {lines.map((line, i) => (
            <tr key={i}>

              <td>

                <input
                  value={
                    ledgers.find(l => l.id === line.ledgerId)?.name || ""
                  }
                  onFocus={() => {
                    setActiveRow(i);
                    setShowPopup(true);
                  }}
                  readOnly
                  className="border p-1 w-full cursor-pointer"
                />

              </td>

              <td>
                <input
                  ref={el => (refs.current[i * 3 + 1] = el)}
                  value={line.debit}
                  onChange={e => updateLine(i, "debit", e.target.value)}
                  onKeyDown={e => handleKeyDown(e, i * 3 + 2)}
                  disabled={
  voucherType === "PAYMENT" &&
  isCashOrBank(getLedgerName(line.ledgerId))
}
                />
              </td>

              <td>
                <input
                  ref={el => (refs.current[i * 3 + 2] = el)}
                  value={line.credit}
                  onChange={e => updateLine(i, "credit", e.target.value)}
                  onKeyDown={e => handleKeyDown(e, (i + 1) * 3)}
                  disabled={
  voucherType === "RECEIPT" &&
  isCashOrBank(getLedgerName(line.ledgerId))
}
                />
              </td>

            </tr>
          ))}
        </tbody>

      </table>
      {showPopup && activeRow !== null && (
  <LedgerSearchPopup
    ledgers={ledgers}
   onSelect={(ledger) => {

  const updated = [...lines];
  const row = updated[activeRow];

  row.ledgerId = ledger.id;

  // 🔥 PAYMENT LOGIC
  if (voucherType === "PAYMENT") {

    if (isCashOrBank(ledger.name)) {
      row.credit = row.debit || "";
      row.debit = "";
    } else {
      row.debit = row.credit || "";
      row.credit = "";
    }

  }

  // 🔥 RECEIPT LOGIC
  if (voucherType === "RECEIPT") {

    if (isCashOrBank(ledger.name)) {
      row.debit = row.credit || "";
      row.credit = "";
    } else {
      row.credit = row.debit || "";
      row.debit = "";
    }

  }

  setLines(updated);
  setShowPopup(false);

  // move focus
  refs.current[activeRow * 3 + 1]?.focus();
}}
    onClose={() => setShowPopup(false)}
  />
)}

      {/* TOTAL */}
      <div className="flex justify-end gap-10 mt-4 font-bold">
        <span>Debit: ₹ {totalDebit}</span>
        <span>Credit: ₹ {totalCredit}</span>
      </div>

      {/* SAVE */}
      <button
        onClick={saveVoucher}
        className="bg-green-600 text-white px-6 py-2 mt-4"
      >
        Save Voucher
      </button>

    </div>
  );
};

export default VoucherForm;