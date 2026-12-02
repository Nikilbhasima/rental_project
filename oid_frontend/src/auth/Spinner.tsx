export default function Spinner({ text }: { text: string }) {
  return (
    <div className="page">
      <div className="status">
        <div className="spinner" />
        <div>{text}</div>
      </div>
    </div>
  );
}