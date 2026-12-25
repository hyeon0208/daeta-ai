'use client'

import Link from 'next/link'
import { useLatest, type Latest } from '../../platform/useLatest'
import { OfflineNotice } from '../../shared/ui/OfflineNotice'
import ui from '../../shared/ui/screen.module.css'
import type { Branch } from './api'
import { AskQuestionForm } from './AskQuestionForm'
import { InviteFriends } from './InviteFriends'
import { MemberList } from './MemberList'
import { isOver, QuestionList } from './QuestionList'

const MOST_MEMBERS = 20

export function BranchScreen({ inviteCode, first }: { inviteCode: string; first: Latest<Branch> }) {
  const { data: branch, offline, readNow } = useLatest(`/b/${inviteCode}/latest`, first)
  const { branchName, members, membersNeeded, myMemberId, questions, canAsk } = branch

  return (
    <>
      <OfflineNotice offline={offline} />
      <header className={ui.top}>
        <h1>{branchName}</h1>
      </header>
      <main className={ui.page}>
        {membersNeeded > 0 && <InviteFriends inviteCode={inviteCode} membersNeeded={membersNeeded} />}
        {canAsk && <AskQuestionForm inviteCode={inviteCode} myMemberId={myMemberId} onRefused={readNow} />}
        {membersNeeded === 0 && !canAsk && <MyOpenQuestion inviteCode={inviteCode} branch={branch} />}
        {questions.length > 0 && <QuestionList inviteCode={inviteCode} questions={questions} />}
        <MemberList members={members} myMemberId={myMemberId} />
        {membersNeeded === 0 && members.length < MOST_MEMBERS && (
          <InviteFriends inviteCode={inviteCode} membersNeeded={0} />
        )}
      </main>
    </>
  )
}

function MyOpenQuestion({ inviteCode, branch }: { inviteCode: string; branch: Branch }) {
  // The list names who asked by nickname, and no two members of a branch have the same one.
  const me = branch.members.find(({ memberId }) => memberId === branch.myMemberId)
  const mine = branch.questions.find((question) => question.askerNickname === me?.nickname && !isOver(question))
  return (
    <div className={ui.tightStack}>
      <h2 className={ui.big}>먼저 올린 질문이 끝나면 다시 물어볼 수 있어요</h2>
      {mine && (
        <Link className={ui.link} href={`/b/${inviteCode}/q/${mine.questionId}`}>
          내가 올린 질문 보기
        </Link>
      )}
    </div>
  )
}
