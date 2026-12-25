import type { ReactNode } from 'react'
import ui from '../../shared/ui/screen.module.css'

type NameFieldProps = { name: string; label: string; example: string; longest: number }

export function NameField({ name, label, example, longest }: NameFieldProps) {
  return (
    <label className={ui.field}>
      <span>{label}</span>
      <input
        className={ui.input}
        name={name}
        placeholder={`예: ${example}`}
        maxLength={longest}
        required
        // Something other than space.
        pattern=".*\S.*"
        autoComplete="off"
      />
    </label>
  )
}

/** What everyone fills in and is told before they play. */
export function MemberFields({ moreRules }: { moreRules?: ReactNode }) {
  return (
    <>
      <NameField name="nickname" label="내 닉네임" example="민지" longest={10} />
      <label className={ui.check}>
        <input type="checkbox" name="ageConfirmed" required /> 만 14세 이상이에요
      </label>
      <ul className={ui.rules}>
        <li>판이 끝나면 누가 답을 썼는지 꼭 공개돼요.</li>
        <li>이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.</li>
        {moreRules}
      </ul>
    </>
  )
}
