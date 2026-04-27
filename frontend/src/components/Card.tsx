interface Props {
  title: string;
  value: number | string;
}

export default function Card({ title, value }: Props) {
  return (
     <div className="bg-white p-6 shadow rounded">
    <h2 className="text-gray-500">{title}</h2>
    <p className="text-xl font-bold mt-2">
      ₹ {value ? Number(value).toFixed(2) : "0.00"}
    </p>
  </div>
  );
}