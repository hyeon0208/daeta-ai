import type { components } from './schema'

export type Department = components['schemas']['QuestionResponse']['department']

export const DEPARTMENT_NAMES: Record<Department, string> = {
  MOM_NAGGING: '엄마 잔소리',
  BOSS: '사장님 말투',
  DIALECT: '사투리',
  FORTUNE: '운세',
  MEME: '밈',
}
