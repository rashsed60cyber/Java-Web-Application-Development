const $ = id => document.getElementById(id);
let round, questions, previous;
function show(id) {
  document.querySelectorAll('section').forEach(s => s.hidden = s.id !== id);
  $('board').hidden = id === 'scores';
  $('error').textContent = '';
  window.scrollTo(0,0);
}
async function request(path, options) {
  const response = await fetch(path, options);
  if (response.status === 409) {
    show('home');
    throw Error('Round expired. Please start again.');
  }
  if (!response.ok) throw Error(response.status === 400 ?
    'Check the name and answers. Use whole numbers for the first two questions.' : 'Server error. Please retry.');
  return response.json();
}
function bind(id, action) {
  const element = $(id);
  element.addEventListener(element.tagName === 'FORM' ? 'submit' : 'click', async event => {
    event.preventDefault();
    const button = event.submitter || element;
    button.disabled = true;
    try { await action(); }
    catch(e) { $('error').textContent = e.message; }
    finally { button.disabled = false; }
  });
}
function row(id, values) {
  const tr = $(id).insertRow();
  values.forEach(value => tr.insertCell().textContent = value);
}
bind('start', async () => {
  round = await request('/start?' + new URLSearchParams({name:$('player').value}), {method:'POST'});
  $('who').textContent = round.name + ' / NORMAL';
  const trig = t => t.function + '(' + t.degrees + '°)';
  questions = ['Is ' + round.number + ' prime?', round.dividend + ' % ' + round.divisor,
               trig(round.first), trig(round.second)];
  $('cards').replaceChildren();
  questions.forEach((q,i) => {
    const label = document.createElement('label');
    const title = document.createElement('small');
    title.textContent = '0' + (i+1) + ' / ' + ['PRIME','MODULUS','TRIGONOMETRY','TRIGONOMETRY'][i]
      + ' · ' + (i < 2 ? 2 : 3) + ' PTS';
    const text = document.createElement('b');
    text.textContent = q;
    const input = document.createElement('input');
    input.name = 'answer';
    input.required = true;
    input.inputMode = 'decimal';
    input.pattern = i === 0 ? '[01]' : i === 1 ? '-?[0-9]+' : '-?([0-9]+([.][0-9]*)?|[.][0-9]+)';
    input.placeholder = i === 0 ? '1 = prime, 0 = not prime' : i === 1 ? 'Integer remainder' : 'Decimal value';
    label.append(title,text,input);
    $('cards').append(label);
  });
  show('play');
});
bind('quiz', async () => {
  const answers = new FormData($('quiz')).getAll('answer');
  const result = await request('/submit', {method:'POST',headers:{'Content-Type':'application/json'},
    body:JSON.stringify({id:round.id,answers})});
  $('message').textContent = round.name + ', your result';
  $('total').textContent = result.score + ' / 10';
  $('review').replaceChildren();
  questions.forEach((q,i) => row('review',[q,answers[i],Number(result.correct[i].toFixed(4)), '+'+result.marks[i]]));
  show('result');
});
bind('board', async () => {
  const scores = await request('/scores');
  previous = document.querySelector('section:not([hidden])').id;
  $('ranking').replaceChildren();
  scores.forEach((s,i) => row('ranking',[i+1,s.name,s.score+' / 10',s.difficulty,s.time]));
  $('empty').hidden = scores.length > 0;
  show('scores');
});
bind('back', () => show(previous));
bind('again', () => show('home'));
