import Link from "next/link";

export function BrandMark({ compact = false }: { compact?: boolean }) {
  return (
    <Link href="/" className="flex items-center gap-3 text-primary">
      <svg
        viewBox="0 0 48 48"
        className="h-10 w-10 shrink-0"
        aria-hidden
      >
        <circle cx="24" cy="24" r="22.5" fill="none" stroke="#1F4D3A" strokeWidth="1.5" />
        <path
          d="M24 36c-4.2-2.8-9-8.2-9-14.2 0-4 2.6-7.3 6.2-8.4 1.4 3.6 3.8 6.2 2.8 10.4 2.4-3.2 4.6-8.6 3.2-13.3C32.4 11.8 35 16 35 21.8 35 27.8 28.2 33.2 24 36z"
          fill="#8FAF91"
        />
        <circle cx="24" cy="16.5" r="2.2" fill="#1F4D3A" />
        <path
          d="M24 18.5c-3.4 1.2-5.4 4.2-5.6 7.6 1.8-1 4-.8 5.6.6 1.6-1.4 3.8-1.6 5.6-.6-.2-3.4-2.2-6.4-5.6-7.6z"
          fill="#1F4D3A"
        />
      </svg>
      <span className="leading-tight">
        <span className="block font-serif text-xl tracking-[0.12em]">Ojas</span>
        {compact ? null : (
          <span className="mt-0.5 block text-[10px] font-medium uppercase tracking-[0.22em] text-sage">
            Ayurveda · Fitness · Balance
          </span>
        )}
      </span>
    </Link>
  );
}
