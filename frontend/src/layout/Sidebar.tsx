export default function Sidebar() {
  return (
    <div className="w-64 bg-gray-900 text-white h-full p-4">
      <h2 className="text-xl font-bold mb-6">BuzzBooks ERP</h2>

      <nav className="space-y-3">
        <a href="/" className="block hover:text-gray-300">Dashboard</a>
        <a href="/voucher" className="block hover:text-gray-300">Create Voucher</a>
        <a href="/manage-ledgers" className="block hover:text-gray-300">Manage Ledgers</a>
        <a href="/ledger-tree" className="block hover:text-gray-300">Ledger Tree</a>
        <a href="/ledgers" className="block hover:text-gray-300">Create Ledger</a>
        <a href="/trial-balance" className="block hover:text-gray-300">Trial Balance</a>
        <a href="/profit-loss" className="block hover:text-gray-300">Profit & Loss</a>
        <a href="/balance-sheet" className="block hover:text-gray-300">Balance Sheet</a>
      </nav>
    </div>
  );
}