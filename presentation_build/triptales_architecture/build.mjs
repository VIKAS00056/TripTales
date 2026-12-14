import fs from 'node:fs/promises';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { Presentation, PresentationFile } from 'file:///C:/Program%20Files/WindowsApps/OpenAI.CodexPrimaryRuntime.v26-1112-737-0_26.1112.737.0_x64__3k8sg7r9htsxt/dependencies/node/node_modules/@oai/artifact-tool/dist/artifact_tool.mjs';
const workspaceDir='C:/Users/vvkal/AndroidStudioProjects/TripTales';
const SKILL_DIR='C:/Users/vvkal/.codex/plugins/cache/openai-primary-runtime/presentations/26.1112.11217/skills/presentations';
const RUNTIME_PYTHON='C:/Program Files/WindowsApps/OpenAI.CodexPrimaryRuntime.v26-1112-737-0_26.1112.737.0_x64__3k8sg7r9htsxt/dependencies/python/python.exe';
const TMP_DIR=path.join(workspaceDir,'presentation_build/triptales_architecture');
const FINAL_PPTX=path.join(workspaceDir,'presentation_output/TripTales-Architecture.pptx');
const presentation=Presentation.create({slideSize:{width:1280,height:720}});
const slide=presentation.slides.add(); slide.background.fill='#F6F8FB';
const box=(name,geometry,left,top,width,height,fill,stroke='#C9D4E2')=>slide.shapes.add({name,geometry,position:{left,top,width,height},fill,line:{style:'solid',fill:stroke,width:1}});
const text=(name,value,left,top,width,height,fontSize,color,bold=false)=>{const s=box(name,'textbox',left,top,width,height,'none','none');s.text=value;s.text.style={fontFamily:'Arial',fontSize,color,bold};return s;};
text('title','TripTales app architecture',72,48,1100,54,38,'#14243A',true);
text('subtitle','How a trip request travels from the Android app to stored data',74,108,1100,30,18,'#52647A');
const y=238,h=204,w=238,xs=[70,367,664,961],fills=['#E9F2FF','#EEF4FA','#EAF6F1','#FFF4E5'];
const labels=[['ANDROID APP','Java · Android','Screens, trip flows','Retrofit API client'],['REST API','HTTP + JSON','Auth and trip endpoints','Search · save · comments'],['SPRING BOOT','Java · Spring Boot','Controllers and services','JWT security · JPA'],['MYSQL DATABASE','Relational data','Users · trips · routes','Expenses · likes · comments']];
for(let i=0;i<4;i++){box(`layer-${i}`,'roundRect',xs[i],y,w,h,fills[i]);text(`layer-title-${i}`,labels[i][0],xs[i]+18,y+23,w-36,29,17,'#18324F',true);text(`layer-tech-${i}`,labels[i][1],xs[i]+18,y+67,w-36,27,18,'#1557A6',true);text(`layer-details-${i}`,`${labels[i][2]}\n${labels[i][3]}`,xs[i]+18,y+112,w-36,62,16,'#33465D');}
for(let i=0;i<3;i++)box(`flow-arrow-${i}`,'rightArrow',xs[i]+w+8,y+77,58,44,'#6D8FB8','none');
text('mobile-flow','The app sends a request and receives a response',252,485,780,32,18,'#33465D',true);
text('data-flow','Spring Boot validates the request, applies app logic, and reads or writes through JPA.',132,550,1030,54,19,'#52647A');
text('api-note','The REST API is the boundary exposed by the Spring Boot service.',132,611,1030,30,16,'#52647A');
await fs.mkdir(path.dirname(FINAL_PPTX),{recursive:true}); await fs.mkdir(TMP_DIR,{recursive:true});
const png=await presentation.export({slide,format:'png',scale:1}); await fs.writeFile(path.join(TMP_DIR,'slide-01.png'),new Uint8Array(await png.arrayBuffer()));
const {finalizePresentation}=await import(pathToFileURL(path.join(SKILL_DIR,'container_tools/artifact_tool_utils.mjs')).href);
const candidatePath=path.join(TMP_DIR,'candidate.pptx'); await (await PresentationFile.exportPptx(presentation)).save(candidatePath);
const result=await finalizePresentation({explicitTotalSlideCount:1,workspaceDir,candidatePath,finalPath:FINAL_PPTX,pythonExecutable:RUNTIME_PYTHON,integrityValidatorPath:path.join(SKILL_DIR,'container_tools/inspect_presentation_package_integrity.py'),layoutValidatorPath:path.join(SKILL_DIR,'container_tools/inspect_presentation_layout_geometry.py'),layoutArgs:['--expected-slide-size-emu','12192000,6858000','--validate-bullet-geometry','--validate-heading-fit'],requiredNativeTableOwnerSlides:[],fontPolicy:{basis:'design',families:['Arial']},verifyArtifactToolImport:true,receiptPath:path.join(TMP_DIR,'TripTales-Architecture.validation.json')}); console.log(JSON.stringify(result));


