import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { branchExample, memberId } from '../../test/examples'
import { MemberList } from './MemberList'

describe('MemberList', () => {
  it('shows scores in the order the members came, not as a ranking', () => {
    render(<MemberList members={branchExample().members} myMemberId={memberId(2)} />)

    expect(screen.getByRole('heading')).toHaveTextContent('구성원 4명')
    expect(screen.getAllByRole('listitem').map((row) => row.textContent)).toEqual([
      '민지 지점장1점',
      '준호 나0점',
      '서연3점',
      '도윤2점',
    ])
  })
})
