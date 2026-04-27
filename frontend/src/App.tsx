import { BrowserRouter, Routes, Route } from "react-router-dom";
import Layout from "./layout/Layout";
import Dashboard from "./pages/Dashboard";
import VoucherForm from "./pages/VoucherForm";
import ProfitLoss from "./pages/ProfitLoss";
import TrialBalance from "./pages/TrialBalance";
import LedgerForm from "./pages/LedgerForm";
import ManageLedgers from "./pages/ManageLedgers";
import LedgerTree from "./pages/LedgerTree";

function App() {
  return (
    <BrowserRouter>
      <Layout>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/voucher" element={<VoucherForm />} />
          <Route path="/ledgers" element={<LedgerForm />} />
          <Route path="/manage-ledgers" element={<ManageLedgers />} />
          <Route path="/ledger-tree" element={<LedgerTree />} />
          <Route path="/trial-balance" element={<TrialBalance />} />
          <Route path="/profit-loss" element={<ProfitLoss />} />
        </Routes>
      </Layout>
    </BrowserRouter>
  );
}

export default App;