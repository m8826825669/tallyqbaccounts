import Sidebar from "./Sidebar";
import Navbar from "./Navbar";
import { useState } from "react";

const Layout = ({ children }: { children: React.ReactNode }) => {
    const [open, setOpen] = useState(false);

  return (
      <div className="flex h-screen overflow-hidden">
          {/* Sidebar */}
           <div
        className={`fixed z-40 inset-y-0 left-0 transform 
        ${open ? "translate-x-0" : "-translate-x-full"} 
        md:translate-x-0 transition duration-200`}
          >
              
      <Sidebar />
          </div>
          {/* Overlay (mobile) */}
          {open && (
            <div
              className="fixed inset-0 bg-black opacity-30 md:hidden"
              onClick={() => setOpen(false)}
            />
          )}
      <div className="flex-1 flex flex-col md:ml-64">
        <Navbar toggleSidebar={() => setOpen(!open)} />
        <main className="p-4 md:p-6 overflow-y-auto bg-gray-100">
          {children}
        </main>
      </div>

    </div>
  );
};

export default Layout;