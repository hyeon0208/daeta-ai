import type { Metadata } from 'next'
import { Nanum_Myeongjo } from 'next/font/google'
import './globals.css'

// Served from here, not from Google. Not preloaded: the browser asks for it only where a book is drawn without a serif.
const novelFont = Nanum_Myeongjo({ weight: '400', variable: '--font-novel', display: 'swap', preload: false })

export const metadata: Metadata = {
  title: '다음 문장',
  description: '앞 문장 하나만 보고 이어 쓰세요. 모르는 사람들과 엉뚱한 소설 한 편을 완성해요.',
}

export default function RootLayout({ children }: LayoutProps<'/'>) {
  return (
    <html lang="ko" className={novelFont.variable}>
      <body>{children}</body>
    </html>
  )
}
