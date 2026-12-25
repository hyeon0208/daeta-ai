import ui from './screen.module.css'

// The region stays on the page while it is empty: screen readers only announce what changes inside one they know.
export function OfflineNotice({ offline }: { offline: boolean }) {
  return (
    <div role="status" className={ui.offlineRegion}>
      {offline && <p className={ui.offline}>연결이 끊겼어요. 다시 연결되면 이어서 보여 드릴게요.</p>}
    </div>
  )
}
