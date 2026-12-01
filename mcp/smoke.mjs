import { Client } from '@modelcontextprotocol/sdk/client/index.js';
import { StdioClientTransport } from '@modelcontextprotocol/sdk/client/stdio.js';
import assert from 'node:assert/strict';
const client = new Client({ name: 'smoke', version: '1' });
try {
 await client.connect(new StdioClientTransport({command: process.execPath, args: [new URL('./server.mjs', import.meta.url).pathname]}));
 const tools = await client.listTools();
 assert.deepEqual(tools.tools.map(t=>t.name).sort(), ['get_profile','list_workouts','save_training_plan']);
 const prompts = await client.listPrompts();
 assert.equal(prompts.prompts[0].name, 'fitness_coach');
 console.log('MCP handshake, tools and prompts: OK');
} finally { await client.close(); }
