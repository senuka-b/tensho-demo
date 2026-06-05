export default function Home() {
  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-6 p-8">
      <span className="rounded-full bg-accent px-4 py-1 text-sm font-medium text-accent-foreground">
        Electric cars · Cargo bikes
      </span>
      <h1 className="text-center text-4xl font-semibold tracking-tight">
        Dealership
      </h1>
      <p className="max-w-md text-center text-muted-foreground">
        Browse, compare and find your next vehicle. Vehicle catalog coming
        soon.
      </p>
      <button
        type="button"
        className="rounded-md bg-primary px-5 py-2.5 text-sm font-medium text-primary-foreground transition-colors hover:bg-primary/90 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring"
      >
        Explore vehicles
      </button>
    </main>
  );
}
