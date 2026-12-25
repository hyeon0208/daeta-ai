import { DEPARTMENT_NAMES, type Department } from '../../shared/api/departmentNames'
import ui from '../../shared/ui/screen.module.css'

const VOICES: Record<Department, { how: string; opening: string }> = {
  MOM_NAGGING: { how: '걱정을 잔소리로 바꿔 보세요.', opening: '그런 걸 묻기 전에 밥은 먹었니?' },
  BOSS: { how: '별일 아닌 것도 업무 지시처럼 말해 보세요.', opening: '좋은 질문이에요. 그래서 언제까지 되나요?' },
  DIALECT: { how: '제일 자신 있는 사투리로 편하게 말해 보세요.', opening: '아따, 그걸 여태 몰랐는가?' },
  FORTUNE: { how: '다 아는 듯이 앞날을 봐 주세요.', opening: '오늘은 동쪽에서 온 사람이 답을 들고 있습니다.' },
  MEME: { how: '요즘 단톡방에서 도는 말로 짧게 답해 보세요.', opening: '일단 진정하고 물 한 잔 마셔 봐.' },
}

/** Helps someone who does not know how to begin. */
export function VoiceGuide({ department }: { department: Department }) {
  const { how, opening } = VOICES[department]
  return (
    <div className={ui.panel}>
      <p>
        <b>{DEPARTMENT_NAMES[department]}</b> · {how}
      </p>
      <p className={ui.note}>첫 문장이 막히면: “{opening}”</p>
    </div>
  )
}
