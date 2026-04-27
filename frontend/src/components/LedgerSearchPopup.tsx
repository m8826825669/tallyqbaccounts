import { useEffect, useState } from "react";

interface Ledger {
  id: number;
  name: string;
}

interface Props {
  ledgers: Ledger[];
  onSelect: (ledger: Ledger) => void;
  onClose: () => void;
}

const LedgerSearchPopup = ({ ledgers, onSelect, onClose }: Props) => {

  const [search, setSearch] = useState("");
  const [filtered, setFiltered] = useState<Ledger[]>(ledgers);
  const [activeIndex, setActiveIndex] = useState(0);

  useEffect(() => {
    const result = ledgers.filter(l =>
      l.name.toLowerCase().includes(search.toLowerCase())
    );
    setFiltered(result);
    setActiveIndex(0);
  }, [search, ledgers]);

  const handleKeyDown = (e: any) => {

    if (e.key === "ArrowDown") {
      setActiveIndex(prev => Math.min(prev + 1, filtered.length - 1));
    }

    if (e.key === "ArrowUp") {
      setActiveIndex(prev => Math.max(prev - 1, 0));
    }

    if (e.key === "Enter") {
      onSelect(filtered[activeIndex]);
    }

    if (e.key === "Escape") {
      onClose();
    }
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-20 flex justify-center items-start pt-20">

      <div className="bg-white w-96 shadow-lg rounded p-3">

        <input
          autoFocus
          placeholder="Search ledger..."
          value={search}
          onChange={e => setSearch(e.target.value)}
          onKeyDown={handleKeyDown}
          className="w-full border p-2 mb-2"
        />

        <div className="max-h-60 overflow-y-auto">

          {filtered.map((l, i) => (
            <div
              key={l.id}
              onClick={() => onSelect(l)}
              className={`p-2 cursor-pointer ${
                i === activeIndex ? "bg-blue-100" : ""
              }`}
            >
              {l.name}
            </div>
          ))}

        </div>

      </div>
    </div>
  );
};

export default LedgerSearchPopup;