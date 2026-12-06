%2.
% Fiind dat un numar n pozitiv, se cere sa se determine toate
% descompunerile sale ca suma de numere prime distincte.

% prim(N - int, D - int) - determina daca un numar este prim
% model de flux: (i, i) - determinist
prim(N, D) :-
    D * D > N, !,
    N > 1.
prim(N, D) :-
    D * D < N,
    N mod D =\= 0,
    D1 is D + 1,
    prim(N, D1).

% prim_main(N - int) - apelul catre predicatul prim/2
% model de flux: (i) - determinist
prim_main(N) :-
    prim(N, 2).

% candidat(N - int, E - int) - ofera un element candidat prim (E <= N)
% model de flux: (i, o) - nedeterminist
candidat(E, E).
candidat(N, E) :-
    N > 2,
    N1 is N - 1,
    candidat(N1, E).

% Model matematic (backtracking cu colectoare, ca la combSuma, C5 p5-8):
% col = c1 c2 ... ck, cu c1 < c2 < ... < ck (c1 = ultimul adaugat), S = suma lor
%
% descomp(n, S, c1...ck) =
%   1. c1...ck                                   , daca S = n
%   2. descomp(n, S + e, e ⊕ c1...ck)            , daca S < n, e = candidat(c1 - 1),
%                                                  e prim, S + e <= n
%
% Conditia e < c1 face elementele distincte si evita permutarile
% aceleiasi solutii ([2,3] si [3,2]).

% descomp(N - int, S - int, Col - lista, Rez - lista)
% N - numarul de descompus, S - suma elementelor din Col,
% Col - colectoarea (primele adaugate sunt cele mai mari), Rez - o solutie
% model de flux: (i, i, i, o) - nedeterminist
descomp(N, S, Col, Col) :-
    S =:= N.
descomp(N, S, [H|T], Rez) :-
    S < N,
    H1 is H - 1,
    candidat(H1, E),
    prim_main(E),
    S1 is S + E,
    S1 =< N,
    descomp(N, S1, [E, H|T], Rez).

% descompunere(N - int, Rez - lista)
% predicatul principal: alege primul element (un prim <= N) si porneste
% backtracking-ul
% model de flux: (i, o) - nedeterminist
descompunere(N, Rez) :-
    candidat(N, E),
    prim_main(E),
    descomp(N, E, [E], Rez).

% toate_descompunerile(N - int, L - lista de liste)
% colecteaza toate solutiile cu findall
% model de flux: (i, o) - determinist
toate_descompunerile(N, L) :-
    findall(Rez, descompunere(N, Rez), L).

% Teste:
% ?- toate_descompunerile(10, L).   L = [[3,7],[2,3,5]]
% ?- toate_descompunerile(1, L).    L = []
