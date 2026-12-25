import ui from './screen.module.css'

/** Who wrote an answer: the AI, until the name of a friend turns up. */
export function NameTag({ name }: { name?: string }) {
  return name ? <span className={`${ui.tag} ${ui.nameTag}`}>{name}</span> : <span className={ui.tag}>AI</span>
}
