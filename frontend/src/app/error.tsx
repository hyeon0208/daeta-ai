'use client'

import { DeadEnd } from '../shared/ui/BrandScreen'
import ui from '../shared/ui/screen.module.css'

export default function RouteError({ retry }: { error: unknown; retry: () => void }) {
  return (
    <DeadEnd title="화면을 불러오지 못했어요" text="잠시 뒤에 다시 시도해 주세요.">
      <button type="button" className={ui.button} onClick={() => retry()}>
        다시 시도하기
      </button>
    </DeadEnd>
  )
}
