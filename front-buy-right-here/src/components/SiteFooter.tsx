function SiteFooter() {
  return (
    <footer className="footer footer-center mx-auto mt-16 max-w-7xl rounded bg-base-200/20 backdrop-blur-md border border-white/20 p-10 text-base-content">
      <nav className="grid grid-flow-col gap-4">
        <a className="link link-hover" href="https://github.com/Lerynnx">About Lerynnx</a>
        <a className="link link-hover" href="mailto:contact@buyrighthere.example">Contact</a>
      </nav>
      <nav>
        <div className="grid grid-flow-col gap-4">
          <a href="https://github.com/Lerynnx" aria-label="GitHub">
            <svg aria-hidden="true" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" className="fill-current">
              <path d="M12 .297a12 12 0 0 0-3.79 23.39c.6.11.82-.26.82-.58v-2.24c-3.34.73-4.04-1.61-4.04-1.61-.55-1.39-1.34-1.76-1.34-1.76-1.09-.75.08-.74.08-.74 1.2.08 1.83 1.23 1.83 1.23 1.07 1.83 2.8 1.3 3.49.99.11-.77.42-1.3.76-1.6-2.67-.3-5.47-1.33-5.47-5.93 0-1.31.47-2.38 1.23-3.22-.12-.3-.53-1.52.12-3.18 0 0 1-.32 3.3 1.23a11.5 11.5 0 0 1 6-.03c2.3-1.55 3.3-1.23 3.3-1.23.65 1.66.24 2.88.12 3.18.77.84 1.23 1.91 1.23 3.22 0 4.61-2.8 5.62-5.48 5.92.43.37.81 1.1.81 2.22v3.29c0 .32.22.7.83.58A12 12 0 0 0 12 .297" />
            </svg>
          </a>
        </div>
      </nav>
      <aside>
        <p>Copyright © 2026 - All right reserved by Lerynnx.</p>
      </aside>
    </footer>
  )
}

export default SiteFooter
