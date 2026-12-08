import type { ReactNode } from 'react'
import SiteFooter from '../components/SiteFooter'

type StorefrontLayoutProps = {
  children: ReactNode
  showFooter?: boolean
  backgroundImage?: string
}

function StorefrontLayout({ children, showFooter = true, backgroundImage }: Readonly<StorefrontLayoutProps>) {
  return (
    <main
      className={`min-h-screen px-4 pb-16 sm:px-8 ${
        backgroundImage ? 'bg-fixed bg-cover bg-center bg-no-repeat' : 'bg-base-200'
      }`}
      style={backgroundImage ? { backgroundImage: `url("${backgroundImage}")` } : undefined}
    >
      {children}
      {showFooter && <SiteFooter />}
    </main>
  )
}

export default StorefrontLayout
