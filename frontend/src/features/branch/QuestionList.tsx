import Link from 'next/link'
import { DEPARTMENT_NAMES } from '../../shared/api/departmentNames'
import ui from '../../shared/ui/screen.module.css'
import type { Branch } from './api'

type Question = Branch['questions'][number]

const STATUS_NAMES: Record<Question['status'], string> = {
  WAITING: '대타 구하는 중',
  ANSWERING: '답 쓰는 중',
  GUESSING: '맞히는 중',
  REVEALED: '정체 공개됨',
  CLOSED: '답 없이 닫힘',
}

export const isOver = ({ status }: Question) => status === 'REVEALED' || status === 'CLOSED'

export function QuestionList({ inviteCode, questions }: { inviteCode: string; questions: Question[] }) {
  return (
    <section className={ui.stack}>
      <h2>질문</h2>
      <ul className={ui.list}>
        {questions.map((question) => (
          <li key={question.questionId}>
            <Link href={`/b/${inviteCode}/q/${question.questionId}`}>
              <span className={ui.listText}>{question.text}</span>
              <span className={ui.listMeta}>
                <span>
                  {question.askerNickname} · {DEPARTMENT_NAMES[question.department]}
                </span>
                {isOver(question) ? (
                  <span>{STATUS_NAMES[question.status]}</span>
                ) : (
                  <b>{STATUS_NAMES[question.status]}</b>
                )}
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  )
}
