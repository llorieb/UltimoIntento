const categories = [
  ['countries','Países','Countries'], ['cities','Ciudades','Cities'],
  ['car_brands','Marcas de autos','Car brands'], ['rock_bands','Bandas de rock','Rock bands'],
  ['football_teams','Equipos de fútbol','Football teams'], ['movies','Películas','Movies']
];
const states = ['inicio','duda','concentracion','nervios','apuro','ultimo_intento','sin_intentos','victoria'];
const language = document.querySelector('#language');
const change = document.querySelector('#change');
let english = navigator.language.startsWith('en');
let stage = 0;
for (const [name, es, en] of categories) {
  const figure = document.createElement('figure');
  figure.innerHTML = '<img alt="" src="assets/category_' + name + '.png"><figcaption></figcaption>';
  const caption = figure.querySelector('figcaption');
  caption.textContent = es;
  caption.dataset.en = en;
  document.querySelector('.grid').append(figure);
}
const translated = document.querySelectorAll('[data-en]');
for (const element of translated) element.dataset.es = element.textContent;

function portrait() {
  const dots = document.querySelector('#dots');
  document.querySelector('#face').src = 'assets/personaje_' + states[stage] + '.png';
  dots.replaceChildren();
  if (stage === 7) {
    dots.textContent = '★';
    change.textContent = english ? 'You won! · Restart ↻' : '¡Ganaste! · Reiniciar ↻';
    return;
  }
  const color = ['#105bc0','#105bc0','#105bc0','#ffba00','#ff8000','#e82839'][stage];
  for (let i = 0; i < 6; i++) {
    const dot = document.createElement('i');
    if (i < 6 - stage) dot.style.background = dot.style.borderColor = color;
    dots.append(dot);
  }
  const action = stage === 6 ? ['Ver victoria','See victory'] : ['Ver otro gesto','Next expression'];
  change.textContent = (6 - stage) + '/6 · ' + action[Number(english)] + ' →';
}
function render() {
  document.documentElement.lang = english ? 'en' : 'es';
  document.title = (english ? 'Last Guess' : 'Último Intento') + ' · Android';
  language.textContent = english ? 'Español' : 'English';
  language.lang = english ? 'es' : 'en';
  document.querySelector('footer a').href = 'privacy-policy.html' + (english ? '' : '#es');
  for (const element of translated) element.textContent = english ? element.dataset.en : element.dataset.es;
  portrait();
}
language.onclick = () => { english = !english; render(); };
change.onclick = () => { stage = (stage + 1) % states.length; portrait(); };
render();
