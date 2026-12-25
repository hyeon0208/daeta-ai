import type { Metadata } from 'next'
import './globals.css'

export const metadata: Metadata = {
  title: '대타AI',
  description: '한 명이 AI인 척 답을 쓰면 나머지가 누구인지 맞혀요. 단톡방 친구 네 명이 모이면 시작해요.',
}

export default function RootLayout({ children }: LayoutProps<'/'>) {
  return (
    <html lang="ko">
      <body>{children}</body>
    </html>
  )
}
