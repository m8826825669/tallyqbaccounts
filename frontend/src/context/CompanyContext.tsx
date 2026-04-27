import { createContext, useContext, useState } from "react";

interface Company {
  id: string;
  name: string;
}

interface CompanyContextType {
  company: Company | null;
  setCompany: (c: Company) => void;
}

const CompanyContext = createContext<CompanyContextType | null>(null);

export const CompanyProvider = ({ children }: any) => {
  const [company, setCompany] = useState<Company | null>(null);

  return (
    <CompanyContext.Provider value={{ company, setCompany }}>
      {children}
    </CompanyContext.Provider>
  );
};

export const useCompany = () => {
  const ctx = useContext(CompanyContext);
  if (!ctx) throw new Error("CompanyContext missing");
  return ctx;
};