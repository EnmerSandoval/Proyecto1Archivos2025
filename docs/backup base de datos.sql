--
-- PostgreSQL database dump
--

-- Dumped from database version 16.10
-- Dumped by pg_dump version 17.5

-- Started on 2025-09-25 10:34:37

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 5074 (class 0 OID 25178)
-- Dependencies: 222
-- Data for Name: agencia; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.agencia (id_agencia, nombre, direccion, tipo) FROM stdin;
1	Sucursal Central	Zona 3 Quetzaltenango	SEDE
3	Sucursal Norte	Zona 2 Quetzaltenango	SEDE
4	Sucursal Sur	Zona 7 Quetzaltenango	SEDE
5	Bodega Central	Zona 1 Quetzaltenango	BODEGA
\.


--
-- TOC entry 5082 (class 0 OID 25248)
-- Dependencies: 230
-- Data for Name: asistencia; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.asistencia (id_asistencia, id_cliente, id_agencia, id_trainer, fecha_hora) FROM stdin;
1	3	1	4	2025-09-25 10:00:21.965907-06
\.


--
-- TOC entry 5068 (class 0 OID 25136)
-- Dependencies: 216
-- Data for Name: cat_estado; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.cat_estado (id_estado, nombre, activo) FROM stdin;
1	ACTIVO	t
2	INACTIVO	t
\.


--
-- TOC entry 5072 (class 0 OID 25166)
-- Dependencies: 220
-- Data for Name: cat_estado_solicitud; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.cat_estado_solicitud (id_estado, nombre, activo) FROM stdin;
1	PENDIENTE	t
2	APROBADA	t
3	RECHAZADA	t
\.


--
-- TOC entry 5070 (class 0 OID 25146)
-- Dependencies: 218
-- Data for Name: cat_metodo_pago; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.cat_metodo_pago (id_metodo, nombre, activo) FROM stdin;
1	EFECTIVO	t
2	TRANSFERENCIA	t
3	TARJETA	t
\.


--
-- TOC entry 5080 (class 0 OID 25234)
-- Dependencies: 228
-- Data for Name: cliente; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.cliente (id_cliente, cui, nombre, telefono, email, fecha_registro, id_estado, id_plan, fecha_fin_plan) FROM stdin;
1	1234567890101	Cliente Demo	5555-0000	demo@fit.com	2025-09-25	1	\N	2025-11-24
3	8374384	victor	9348347	vict@gmail.com	2025-09-25	1	2	2025-10-24
2	938423904	LUIS DAVID CONTRERAS	83477374	lusitio@gmail.com	2025-09-25	1	2	2026-05-24
\.


--
-- TOC entry 5084 (class 0 OID 25271)
-- Dependencies: 232
-- Data for Name: entrenador_cliente; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.entrenador_cliente (id_asignacion, id_trainer, id_cliente, fecha_asignacion, motivo) FROM stdin;
1	4	2	2025-09-25	\N
2	3	3	2025-09-25	\N
\.


--
-- TOC entry 5090 (class 0 OID 25349)
-- Dependencies: 238
-- Data for Name: maquina; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.maquina (id_maquina, nombre, categoria, id_estado) FROM stdin;
\.


--
-- TOC entry 5091 (class 0 OID 25361)
-- Dependencies: 239
-- Data for Name: maquinas_agencia; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.maquinas_agencia (id_agencia, id_maquina, cantidad, id_estado) FROM stdin;
\.


--
-- TOC entry 5095 (class 0 OID 25588)
-- Dependencies: 243
-- Data for Name: pago_membresia; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.pago_membresia (id_pago, id_cliente, id_plan, fecha_pago, meses, periodo_inicio, periodo_fin, monto, id_metodo, id_agencia, id_usuario, referencia) FROM stdin;
1	1	1	2025-09-25 03:29:01.01506-06	2	2025-09-25	2025-11-24	200.00	1	1	2	Pago demo
2	3	2	2025-09-25 07:53:43.286633-06	1	2025-09-25	2025-10-24	171.00	1	1	2	\N
3	2	2	2025-09-25 09:10:06.685162-06	4	2025-09-25	2026-01-24	684.00	3	1	2	Pago en mostrador
\.


--
-- TOC entry 5093 (class 0 OID 25572)
-- Dependencies: 241
-- Data for Name: plan_membresia; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.plan_membresia (id_plan, nombre, precio, descuento) FROM stdin;
1	BASICA	100.00	0.00
2	INTERMEDIA	180.00	5.00
3	PREMIUM	250.00	10.00
\.


--
-- TOC entry 5086 (class 0 OID 25289)
-- Dependencies: 234
-- Data for Name: rutina; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.rutina (id_rutina, id_cliente, id_trainer, cuerpo_muscular, nombre_objetivo, numero_series, explicaciones, duracion_min, id_estado, fecha_inicio, created_at) FROM stdin;
\.


--
-- TOC entry 5088 (class 0 OID 25318)
-- Dependencies: 236
-- Data for Name: solicitud_cambio_entrenador; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.solicitud_cambio_entrenador (id_solicitud, id_cliente, id_trainer_nuevo, id_trainer_actual, observaciones, id_estado, fecha_solicitud, fecha_resolucion) FROM stdin;
\.


--
-- TOC entry 5076 (class 0 OID 25187)
-- Dependencies: 224
-- Data for Name: tipo_rol; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.tipo_rol (id_rol, nombre) FROM stdin;
1	ADMIN
3	RECEPCIONISTA
4	ENTRENADOR
\.


--
-- TOC entry 5078 (class 0 OID 25196)
-- Dependencies: 226
-- Data for Name: usuario; Type: TABLE DATA; Schema: public; Owner: fit_user
--

COPY public.usuario (id_usuario, cui, nombre, apellidos, telefono, username, password_hash, id_agencia, id_estado, created_at, salt, id_rol) FROM stdin;
3	2203846681201	JULIO	FONSECA	86738404	julio	57834f4ce8c99aaab24787c2ef9051d3bd0adbd79013b154410710a0b3f4b527	1	1	2025-09-25 01:51:54.318061-06	16	4
4	1122334455	JUAN	CASIA	12345678	juancasia	a8a1be0a1b83c956fca3b0593e6bf49735c2fd63ea773730077769afa1268787	1	1	2025-09-25 05:04:49.843495-06	fd87069ff4f537cdc7c7ac924e275e3a	4
5	94785345	LUIS ALBERTO	SANTIZO	38479384	luisito	1a01ff054ca88b95a68af819d250d62a146d8a86643573cd3136b734f086a775	5	1	2025-09-25 07:25:31.737974-06	56387d67ca1f0406def7090c1ec935d3	4
2	3301795511201	Enmer	Sandoval	56346098	admin	57834f4ce8c99aaab24787c2ef9051d3bd0adbd79013b154410710a0b3f4b527	1	1	2025-09-24 11:24:13.548732-06	16	3
\.


--
-- TOC entry 5119 (class 0 OID 0)
-- Dependencies: 221
-- Name: agencia_id_agencia_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.agencia_id_agencia_seq', 5, true);


--
-- TOC entry 5120 (class 0 OID 0)
-- Dependencies: 229
-- Name: asistencia_id_asistencia_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.asistencia_id_asistencia_seq', 1, true);


--
-- TOC entry 5121 (class 0 OID 0)
-- Dependencies: 215
-- Name: cat_estado_id_estado_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.cat_estado_id_estado_seq', 4, true);


--
-- TOC entry 5122 (class 0 OID 0)
-- Dependencies: 219
-- Name: cat_estado_solicitud_id_estado_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.cat_estado_solicitud_id_estado_seq', 6, true);


--
-- TOC entry 5123 (class 0 OID 0)
-- Dependencies: 217
-- Name: cat_metodo_pago_id_metodo_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.cat_metodo_pago_id_metodo_seq', 3, true);


--
-- TOC entry 5124 (class 0 OID 0)
-- Dependencies: 227
-- Name: cliente_id_cliente_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.cliente_id_cliente_seq', 3, true);


--
-- TOC entry 5125 (class 0 OID 0)
-- Dependencies: 231
-- Name: entrenador_cliente_id_asignacion_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.entrenador_cliente_id_asignacion_seq', 2, true);


--
-- TOC entry 5126 (class 0 OID 0)
-- Dependencies: 237
-- Name: maquina_id_maquina_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.maquina_id_maquina_seq', 1, false);


--
-- TOC entry 5127 (class 0 OID 0)
-- Dependencies: 242
-- Name: pago_membresia_id_pago_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.pago_membresia_id_pago_seq', 3, true);


--
-- TOC entry 5128 (class 0 OID 0)
-- Dependencies: 240
-- Name: plan_membresia_id_plan_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.plan_membresia_id_plan_seq', 3, true);


--
-- TOC entry 5129 (class 0 OID 0)
-- Dependencies: 233
-- Name: rutina_id_rutina_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.rutina_id_rutina_seq', 1, false);


--
-- TOC entry 5130 (class 0 OID 0)
-- Dependencies: 235
-- Name: solicitud_cambio_entrenador_id_solicitud_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.solicitud_cambio_entrenador_id_solicitud_seq', 1, false);


--
-- TOC entry 5131 (class 0 OID 0)
-- Dependencies: 223
-- Name: tipo_rol_id_rol_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.tipo_rol_id_rol_seq', 4, true);


--
-- TOC entry 5132 (class 0 OID 0)
-- Dependencies: 225
-- Name: usuario_id_usuario_seq; Type: SEQUENCE SET; Schema: public; Owner: fit_user
--

SELECT pg_catalog.setval('public.usuario_id_usuario_seq', 5, true);


-- Completed on 2025-09-25 10:34:37

--
-- PostgreSQL database dump complete
--

