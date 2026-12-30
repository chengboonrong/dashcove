const screenImage = document.querySelector('#screen')
const layouts = document.querySelectorAll('[data-layout]')
const modes = document.querySelectorAll('[data-mode]')
const descriptions = {
  Glass: 'Harbor Glass with a silver sedan, FM dial and floating dock',
  Cockpit: 'Cockpit with a clock over illustrated streets and a full-width dock',
  Lite: 'Lite with a large clock and two shortcut tiles'
}
function selectPreview(buttons, selected) {
  buttons.forEach(button => button.setAttribute('aria-pressed', String(button === selected)))
  const layout = document.querySelector('[data-layout][aria-pressed="true"]').dataset.layout
  const mode = document.querySelector('[data-mode][aria-pressed="true"]').dataset.mode
  screenImage.src = 'previews/' + layout + '-1280x720-' + mode + '-en.png'
  screenImage.alt = descriptions[layout] + ' in ' + mode + ' mode'
}
for (const buttons of [layouts, modes]) {
  buttons.forEach(button => button.addEventListener('click', () => selectPreview(buttons, button)))
}
document.querySelector('.controls').hidden = false
const viewer = document.querySelector('dialog')
const movie = viewer.querySelector('video')
if (viewer.showModal && movie.canPlayType('video/mp4')) {
  document.querySelector('#watch').addEventListener('click', event => {
    event.preventDefault()
    viewer.showModal()
    movie.play().catch(() => {})
  })
  document.querySelector('#close').onclick = () => viewer.close()
  viewer.onclick = e => { if (e.target === viewer) viewer.close() }
  viewer.onclose = () => movie.pause()
}
