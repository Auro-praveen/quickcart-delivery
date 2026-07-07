import CustomerLayout from "../components/CustomerLayout.jsx";

export default function SimplePage({ title, children }) {
  return (
    <CustomerLayout title={title}>
      <section className="panel roomy">{children}</section>
    </CustomerLayout>
  );
}
