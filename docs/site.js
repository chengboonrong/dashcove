const screenImage = document.querySelector('#screen')
const modes = document.querySelectorAll('[data-mode]')
document.querySelector('.controls').hidden = false
modes.forEach(button => button.addEventListener('click', () => {
  const mode = button.dataset.mode
  screenImage.src = 'previews/Cockpit-1280x720-' + mode + '.png'
  screenImage.alt = 'Cockpit in ' + mode + ' mode with the silver sedan and radio shortcuts'
  modes.forEach(item => item.setAttribute('aria-pressed', String(item === button)))
}))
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
