# Base remota – fontes dos dados

Arquivo consumido pelo app: [`dados-categorias-ahp-topsis.json`](dados-categorias-ahp-topsis.json)

URL pública (Retrofit):
`https://raw.githubusercontent.com/eliezersilva1994-eng/ahp-topsis-app/main/api/dados-categorias-ahp-topsis.json`

Para incluir um produto, basta acrescentar um objeto na lista `products` da categoria e fazer commit na `main`. O app mostra o novo produto na próxima leitura, sem alterar código (RNF06).

## Critérios usados nos valores

| Critério | Notebooks | Smartphones |
|---|---|---|
| c1 – Desempenho | Geekbench 6 multi-core | Geekbench 6 multi-core |
| c2 – Preço | Preço de lançamento/lista no Brasil (R$) | Preço de lançamento no Brasil (R$) |
| c3 | Bateria em teste independente (horas) | Nota de câmera 1–10 (equipe, com base em reviews) |
| c4 | Peso (kg) | Bateria (mAh) |
| c5 | Nota de construção 1–10 (equipe, com base em reviews) | Armazenamento da versão (GB) |

## Origem de cada valor

Valores marcados com **(est.)** são estimativas da equipe: não encontramos um teste público do modelo exato. Devem ser revistos se surgir fonte melhor.

### Notebooks Corporativos

| Produto | c1 | c2 | c3 | c4 | c5 |
|---|---|---|---|---|---|
| MacBook Pro 14 M5 | 17.926 – Tom's Guide | R$ 21.000 – MacMagazine (base 1 TB) | 16 h – RTINGS | 1,55 kg – ITPro | 10 |
| ThinkPad X1 Carbon Gen 13 | 11.131 – Tom's Hardware / Laptop Mag | R$ 21.599 – Fast Shop | 11,5 h – Laptop Mag | 0,97 kg – Laptop Mag (2,13 lb) | 9 |
| Dell Inspiron 14 5440 | 8.500 (est.) – Core 5 120U | R$ 6.093 – Oficina da Net | 12 h (est.) – bateria 54 Wh | 1,56 kg – Oficina da Net | 7 |
| ThinkPad T14 Gen 6 AMD | 11.500 (est.) – Ryzen AI 7 PRO 350 | R$ 12.500 (est.) | 10 h (est.) | 1,38 kg – Notebookcheck | 9 |

### Smartphones Premium

| Produto | c1 | c2 | c3 | c4 | c5 |
|---|---|---|---|---|---|
| Galaxy S26 Ultra 256 GB | 10.898 – Notebookcheck | R$ 11.499 – Samsung Newsroom BR | 9,5 | 5.000 mAh – UL Benchmarks | 256 |
| iPhone 17 Pro 256 GB | 10.107 – Nanoreview | R$ 11.499 – Oficina da Net | 9,5 | 3.998 mAh – Tecnoblog | 256 |
| Galaxy A56 128 GB | 3.823 – Geekbench Browser | R$ 2.999 – Samsung Newsroom BR | 7,0 | 5.000 mAh – Samsung | 128 |
| Moto G86 Power 512 GB | 2.950 – Nanoreview (média) | R$ 1.900 – Zoom (menor preço) | 6,5 | 6.720 mAh – Tecnoblog | 512 |

> Imagens em `img/`: ilustrações próprias no estilo do protótipo (paleta Oliva & Cobre). Não usamos fotos dos fabricantes para evitar problemas de direitos de imagem e links que quebram.

## Matriz AHP padrão (sugestão inicial do app)

Conferida com o mesmo cálculo do relatório (normalização por coluna + média das linhas, IR = 1,12):

- Notebooks: pesos ≈ 0,474 · 0,186 · 0,088 · 0,082 · 0,170 → **RC = 0,007** (consistente)
- Smartphones: pesos ≈ 0,319 · 0,319 · 0,184 · 0,110 · 0,069 → **RC = 0,008** (consistente)
