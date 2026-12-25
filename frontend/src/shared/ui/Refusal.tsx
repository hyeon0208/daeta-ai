import { refusalText } from '../api/refusalText'
import ui from './screen.module.css'

export function Refusal({ code, typed }: { code: string; typed?: boolean }) {
  return (
    <p role="alert" className={ui.alert}>
      {refusalText(code, typed)}
    </p>
  )
}
