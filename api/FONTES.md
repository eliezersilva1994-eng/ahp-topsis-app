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

| Critério | Veículos Elétricos | Provedores de Nuvem |
|---|---|---|
| c1 | Autonomia elétrica (km, Inmetro/PBEV) – benefício | Custo da instância on-demand Linux, 2 vCPU (USD/h) – custo |
| c2 | Preço de aquisição no Brasil (R$) – custo | Disponibilidade: SLA de instância única (%) – benefício |
| c3 | Tempo de recarga (min; DC 30–80% nos elétricos, AC no híbrido) – custo | Latência média até a região São Paulo (ms) – custo |
| c4 | Seguro anual (R$) – custo | Ecossistema e suporte, nota 1–10 – benefício |
| c5 | Pacote de segurança ADAS, nota 1–10 – benefício | IOPS base do disco padrão de 100 GB – benefício |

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

### Veículos Elétricos (Automobilístico / ESG)

| Produto | c1 | c2 | c3 | c4 | c5 |
|---|---|---|---|---|---|
| BYD Dolphin Mini 2026 | 280 km – [Canal VE](https://canalve.com.br/ficha-tecnica/byd/tudo-sobre-dolphin-mini-2026/) (Inmetro) | R$ 119.990 – Canal VE | 22 min – Canal VE (DC 40 kW) | R$ 4.800 (est.) | 4 (só airbags, sem ADAS) |
| BYD Dolphin GS 2026 | 291 km – [Vrum](https://www.vrum.com.br/ultimas-noticias/2025/07/7195827-byd-dolphin-2026-parte-de-rs-149-990-e-ganha-mais-equipamentos.html) / [Canal VE](https://canalve.com.br/ficha-tecnica/byd/tudo-sobre-dolphin-gs-2026/) | R$ 149.990 – Vrum | 30 min (30–80%, DC 60 kW) – Canal VE | R$ 5.800 (est.) | 5 (sem frenagem automática nem assistente de faixa – Vrum) |
| BYD Song Pro DM-i GL (híbrido plug-in, flex 2027) | 57 km elétrico (PBEV) – [Webmotors](https://www.webmotors.com.br/wm1/noticias/novo-byd-song-pro-flex-estreia-por-r-176990) | R$ 176.990 – Webmotors | 100 min (est.) – só recarga AC 6,6 kW | R$ 6.900 (est.) | 8 (ACC, frenagem automática, faixa – Webmotors) |
| GWM Ora 03 BEV58 2026 | 315 km – [AutoPapo](https://autopapo.com.br/curta/gwm-reduz-preco-do-ora-03-por-r149-990-e-passa-a-custar-menos-que-o-byd-dolphin/) | R$ 149.990 – AutoPapo (jun/2026) | 35 min (est.) | R$ 5.800 (est.) | 9 (ADAS nível 2+, 7 airbags – AutoPapo) |

### Provedores de Nuvem (Infraestrutura B2B)

Comparação de uma máquina equivalente (2 vCPU, uso geral, Linux, sob demanda) com disco padrão de 100 GB.

| Produto | c1 | c2 | c3 | c4 | c5 |
|---|---|---|---|---|---|
| AWS EC2 m7i.large | US$ 0,1008/h – [DoiT](https://www.doit.com/compute/spot/us-east-1/m7i.large) | 99,5% – [AWS SLA](https://aws.amazon.com/compute/sla/) | 12 ms (est.) | 10 | 3.000 – [gp3](https://docs.aws.amazon.com/ebs/latest/userguide/general-purpose.html) |
| Azure VM D2s v5 | US$ 0,096/h – [AzureSpeed](https://www.azurespeed.com/AzureVmPricing/Standard_D2s_v5) | 99,9% (est., VM única com Premium SSD) | 14 ms (est.) | 9 | 3.000 – [Premium SSD v2](https://learn.microsoft.com/azure/virtual-machines/disks-types) |
| Google Compute Engine n2-standard-2 | US$ 0,0971/h – [Holori](https://calculator.holori.com/gcp/vm/n2-standard-2) | 99,9% – [GCE SLA](https://cloud.google.com/compute/sla) | 13 ms (est.) | 8 | 3.600 – Hyperdisk Balanced (6 × 100 GB + 3.000) |
| OCI VM.Standard.E5.Flex (1 OCPU = 2 vCPU, 12 GB) | US$ 0,056/h – [DevZero](https://www.devzero.io/instances/oci/VM.Standard.E5.Flex) | 99,95% (est.) | 15 ms (est.) | 7 | 6.000 – [Balanced, 60 IOPS/GB](https://docs.oracle.com/iaas/Content/Block/Concepts/blockvolumeperformance.htm) |

Notas de ADAS e de ecossistema são avaliações da equipe (1–10). Latência e seguro são estimativas: não há valor público único para o modelo exato.

Matriz AHP padrão das novas categorias (mesmo cálculo do relatório):

- Veículos: pesos ≈ 0,223 · 0,364 · 0,108 · 0,101 · 0,203 → **RC = 0,010** (consistente)
- Nuvem: pesos ≈ 0,244 · 0,402 · 0,137 · 0,079 · 0,137 → **RC = 0,007** (consistente)
