import Link from 'next/link'
import { DeadEnd } from '../shared/ui/BrandScreen'
import ui from '../shared/ui/screen.module.css'

export default function NotFound() {
  return (
    <DeadEnd title="그런 화면이 없어요" text="링크가 잘리지 않았는지 단톡방에서 다시 확인해 주세요.">
      <Link className={ui.button} href="/">
        첫 화면으로 가기
      </Link>
    </DeadEnd>
  )
}
