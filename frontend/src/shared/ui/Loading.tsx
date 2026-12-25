import { BrandScreen } from './BrandScreen'
import ui from './screen.module.css'

export function Loading() {
  return (
    <BrandScreen>
      <p className={ui.soft}>불러오는 중이에요…</p>
    </BrandScreen>
  )
}
