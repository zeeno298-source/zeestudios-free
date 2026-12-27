const assert = require('node:assert/strict');
const {youtubeId} = require('./app.js');
const id = 'M7lc1UVf-VE';
for (const url of ['https://www.youtube.com/watch?v='+id,'https://youtu.be/'+id,'https://m.youtube.com/shorts/'+id,'https://www.youtube.com/embed/'+id]) assert.equal(youtubeId(url),id);
for (const url of ['https://youtube.com.evil.example/watch?v='+id,'javascript:alert(1)','http://youtube.com/watch?v='+id,'https://youtube.com/watch?v=bad','https://user@youtube.com/watch?v='+id]) assert.equal(youtubeId(url),null);
console.log('URL validation tests passed');
