Projeto POO 2025/2026 - Fish fillets NG
Autores: Rodrigo Robalo (129633) , Mohamad Ayoob(130201)

Este documento esclarece decisões de design, opções de implementação tomadas em pontos onde o enunciado permitia flexibilidade, e destaca aspetos arquiteturais relevantes do Motor de Jogo.

1. Decisões de Implementação e Regras de Jogo

- Interação Trap vs Peixe Pequeno:
 Optámos por provocar a morte do Peixe Pequeno se uma armadilha cair verticalmente sobre ele. Isto mantém a coerência com a regra geral de que "o suporte de um objeto pesado provoca a morte". O peixe apenas a atravessa sem morrer se mover horizontalmente por ela.

-Interação Holled Wall e cup:
Optamos por permitir que a cup, ao cair, consiga atravessar a Holled Wall, logo esta consegue atravessar, não só horizontalmente ao ser empurrada por um dos peixes , mas também ao sofrer gravidade

- Armadilha como Objeto Móvel:
Classificamos a Trap como um objeto móvel e ‘Fallable’ afetado pela gravidade.
O enunciado diz que é um objeto pesado, logo permitimos que o peixe a mova de forma indireta, caso esta esteja numa cadeia de objetos.

- Comportamento do krab:
É um enemy, logo não é controlado pelo player, mas estende GameCharacter na mesma. Se o krab ficar em cima do smallFish, o smallFish morre, isto está explicito na função checkSupportFor no GameEngine.

 - Layers:
Definimos a Water como layer 0, os objetos como layer 1 e os game characters como layer 2.

2. Arquitetura e Extensibilidade

-Organização das classes abstratas:
Separamos a classe GameObject em dois, o DynamicObject, como o nome indica são os objetos que mexem, e os StaticObject, que são os objetos que nao sofrem movimentos.
A classe Enemy estende da GameCharacter para distinguir as personagens com os inimigos.

-StaticObject:
Não tem muita utilidade, e até podia ser removida, mas está a servir como um separador que facilita a distinção dos diferentes tipos de objetos.
Decidimos manter a classe, apesar de esta não ser necessária, apenas para nos facilitar a organização e compreensão do trabalho.
- Gravidade:
Usamos a classe abstrata Fallable para os objetos que sofrem gravidade. A cada tick, o gameEngine chama o fall() de cada objeto. A regra de esmagar o fish é feita no checkSupportFor que olha para o que está por cima do peixe e pergunta se ele ainda aguenta com esse peso.


-Interfaces:
Optamos pela criação de 4 interfaces:
Pushable, Weightable, Enterable, DeadlyOnContact.


3.Imagens adicionadas:

-Explosion.png:
Esta aparece durante a explosão da Bomb.

4.High Scores
O sistema guarda os 10 melhores resultados num ficheiro de texto “highscores.txt”
É ordenada pelo menor tempo e, em caso de empate, o menor número de movimentos.
O tempo e movimentos são acumulados ao longo dos níveis. Reiniciar um nível não reinicia o cronómetro total, mas reinicia os movimentos.





