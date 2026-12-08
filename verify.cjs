const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
class Element {
 constructor(){this.children=[];this.classList={toggle(){}}}
 append(...items){this.children.push(...items)}
 add(item){this.append(item)}
 replaceChildren(){this.children=[]}
}
const elements={}, store={}, document={getElementById(id){return elements[id]??=new Element()},createElement(){return new Element()},addEventListener(){}};
const sandbox={document,Option:class{},localStorage:{setItem(k,v){store[k]=v},getItem(k){return store[k]}},assert,console,clearInterval,setTimeout,clearTimeout};
vm.createContext(sandbox);
const run=s=>vm.runInContext(s,sandbox);
run(fs.readFileSync(__dirname+'/app/src/main/assets/studio.js','utf8'));
run(`
for (const name of ['Pads','Mixer','Coach','Song','Projects','Pattern']){tab=name;draw();assert.ok(pageChildren());}
function pageChildren(){return $('page').children.length}
let original=JSON.stringify(song);
propose('Heavy kick',true);assert.ok(preview.remix);assert.equal(JSON.stringify(song),original);
let keep=$('page').children.find(x=>x.textContent==='Save as Remix');keep.onclick();
assert.notEqual(shelf.id,'first');assert.equal(JSON.stringify(shelf.songs.first),original);
assert.equal(song.patterns[0][0][14],.65);
openSong('first');song.mix[2].lock=true;propose('Sparse hats');assert.equal(preview,null);
song.mix[2].lock=false;playing=true;propose('Hat fill');assert.equal(typeof pending,'function');manual();assert.equal(pending,null);assert.equal(JSON.stringify(song),original);
handoff=true;propose('Heavy kick');assert.equal(JSON.stringify(song),original);
let queued=pending;pending=null;queued();assert.notEqual(JSON.stringify(song),original);
$('undo').onclick();assert.equal(JSON.stringify(song),original);
playing=false;song.order=[0,0];propose('Bigger hook',true);assert.deepEqual(preview.alt.order,[0,1]);assert.equal(JSON.stringify(preview.alt.patterns[0]),JSON.stringify(song.patterns[0]));
manual();song.patterns[0].forEach(r=>r.push(...Array(16).fill(0)));assert.equal(bars(song,song.order).length,4);
let fake={sampleRate:44100,createBuffer(ch,n){let v=new Float32Array(n);return {getChannelData:()=>v}}};for(let i=0;i<16;i++)assert.ok(sound(fake,i).getChannelData(0).some(v=>Math.abs(v)>.05));
save();assert.equal(JSON.parse(localStorage.getItem('beatroom.v1')).songs.first.order.length,2);
`);
console.log('PASS: six screens, remix copy, hook isolation, track lock, queued handoff, takeover, undo, multibar arrangement, synth output and project persistence');