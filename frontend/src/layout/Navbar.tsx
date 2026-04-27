import CompanySelector from "../components/CompanySelector";

export default function Navbar({ toggleSidebar }: { toggleSidebar: () => void }) {
  return (
    <div className="bg-white shadow px-4 py-3 flex justify-between items-center">
        <CompanySelector />
      {/* Mobile menu */}
      <button
        className="md:hidden text-xl"
        onClick={toggleSidebar}
      >
        ☰
      </button>

      <h1 className="font-semibold text-sm md:text-lg">
        Financial Management System
      </h1>

      <div>Admin</div>
    </div>
  );
}