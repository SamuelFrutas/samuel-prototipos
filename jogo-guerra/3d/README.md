# Soldado 3D de Arvendia

Este diretório inicia o pipeline 3D real do RTS. O modelo é criado no Blender por geometria 3D, recebe materiais, armature e três ações nomeadas: `Idle`, `Walk` e `Attack`. O jogo principal não é alterado por esta etapa.

## Gerar o GLB

1. Instale o Blender 4.x.
2. Abra o Blender ou execute no terminal:
   ```bash
   blender --background --python criar_soldado_arvendia.py
   ```
3. O arquivo `soldado_arvendia.glb` será exportado nesta pasta.

## Integração futura com Three.js

Carregue o GLB com `GLTFLoader`, use `gltf.scene` como unidade e `gltf.animations` com `AnimationMixer`. Faça cross-fade entre `Idle`, `Walk` e `Attack` conforme o estado da unidade.

## Escopo e honestidade técnica

Este é um primeiro modelo 3D procedural estilizado, modular e rigado para validar escala, silhueta e pipeline. Não é uma escultura AAA nem substitui retopologia, UVs, texturas PBR pintadas à mão ou revisão artística. A exportação precisa ser executada no Blender; este repositório contém o gerador-fonte. O jogo de produção permanece intacto até a aprovação visual e teste de desempenho.
