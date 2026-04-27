import { useEffect, useState } from "react";
import API from "../api/api";

interface Ledger {
  id: number;
  name: string;
  parentId: number | null;
  type?: string;
  balance?: number;
}

const LedgerTree = () => {

  const [ledgers, setLedgers] = useState<Ledger[]>([]);
  const [expanded, setExpanded] = useState<number[]>([]);
  const [hovered, setHovered] = useState<number | null>(null);

  useEffect(() => {
    API.get("/ledgers/1")
      .then(res => setLedgers(res.data))
      .catch(err => console.error(err));
  }, []);

  // 🔹 Build Tree
  const buildTree = (parentId: number | null): any[] => {
    return ledgers
      .filter(l => l.parentId === parentId)
      .map(l => ({
        ...l,
        children: buildTree(l.id)
      }));
  };

  const tree = buildTree(null);

  // 🔹 Expand / Collapse
  const toggle = (id: number) => {
    setExpanded(prev =>
      prev.includes(id)
        ? prev.filter(i => i !== id)
        : [...prev, id]
    );
  };

  const expandAll = () => {
    setExpanded(ledgers.map(l => l.id));
  };

  const collapseAll = () => {
    setExpanded([]);
  };

  // 🔹 Actions
  const deleteLedger = async (id: number) => {
    if (!confirm("Delete this ledger?")) return;

    try {
      await API.delete(`/ledgers/${id}`);
      setLedgers(prev => prev.filter(l => l.id !== id));
    } catch {
      alert("Cannot delete (used in vouchers)");
    }
  };

  // 🔹 Recursive UI
  const renderNode = (node: any, level = 0) => {

    const hasChildren = node.children.length > 0;
    const isOpen = expanded.includes(node.id);

    return (
      <div key={node.id}>

        <div
          className="flex justify-between items-center py-1 px-2 hover:bg-gray-100 group"
          style={{ paddingLeft: `${level * 20}px` }}
          onMouseEnter={() => setHovered(node.id)}
          onMouseLeave={() => setHovered(null)}
        >

          {/* LEFT SIDE */}
          <div className="flex items-center gap-2">

            {hasChildren && (
              <span
                className="cursor-pointer w-4"
                onClick={() => toggle(node.id)}
              >
                {isOpen ? "▼" : "▶"}
              </span>
            )}

            {!hasChildren && <span className="w-4"></span>}

            {/* ICON */}
            <span>
              {hasChildren ? "📁" : "📄"}
            </span>

            {/* NAME */}
            <span className="font-medium">{node.name}</span>

          </div>

          {/* RIGHT SIDE */}
          <div className="flex items-center gap-4">

            {/* BALANCE */}
            <span className="text-sm text-gray-600">
              ₹ {node.balance?.toFixed(2) || "0.00"}
            </span>

            {/* ACTIONS */}
            {hovered === node.id && (
              <div className="flex gap-2">

                <button className="text-blue-600 text-sm">
                  Edit
                </button>

                <button
                  onClick={() => deleteLedger(node.id)}
                  className="text-red-600 text-sm"
                >
                  Delete
                </button>

                <button className="text-green-600 text-sm">
                  + Child
                </button>

              </div>
            )}

          </div>

        </div>

        {/* CHILDREN */}
        {hasChildren && isOpen &&
          node.children.map((child: any) =>
            renderNode(child, level + 1)
          )}
      </div>
    );
  };

  return (
    <div className="p-6">

      {/* HEADER */}
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold">Chart of Accounts</h1>

        <div className="flex gap-3">
          <button
            onClick={expandAll}
            className="bg-blue-600 text-white px-3 py-1 rounded"
          >
            Expand All
          </button>

          <button
            onClick={collapseAll}
            className="bg-gray-600 text-white px-3 py-1 rounded"
          >
            Collapse All
          </button>
        </div>
      </div>

      {/* TREE */}
      <div className="bg-white shadow rounded p-4">

        {tree.length === 0 ? (
          <p className="text-gray-500">No ledgers found</p>
        ) : (
          tree.map(node => renderNode(node))
        )}

      </div>

    </div>
  );
};

export default LedgerTree;