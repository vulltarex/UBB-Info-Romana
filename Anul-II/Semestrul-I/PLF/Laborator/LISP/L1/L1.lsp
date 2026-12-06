; 12.
; a) Definiti o functie care intoarce produsul scalar a doi vectori.
; b) Sa se construiasca o functie care intoarce maximul atomilor numerici
;    dintr-o lista, de la orice nivel.
; c) Sa se scrie o functie care intoarce lista permutarilor unei liste date.
; d) Sa se scrie o functie care intoarce T daca o lista are numar par de
;    elemente pe primul nivel si NIL in caz contrar, fara sa se numere
;    elementele listei.


; ---------------------------------------------------------------- a)
; Model matematic:
; produsScalar(a1...an, b1...bn) =
;   1. 0                                         , daca n = 0
;   2. a1 * b1 + produsScalar(a2...an, b2...bn)  , altfel
;
; (produs-scalar A B) - A, B liste liniare de numere, de aceeasi lungime
; intoarce suma produselor elementelor de pe aceleasi pozitii
(defun produs-scalar (a b)
  (cond
    ((null a) 0)
    (t (+ (* (car a) (car b)) (produs-scalar (cdr a) (cdr b))))
  )
)
; (produs-scalar '(1 2 3) '(4 5 6)) => 32


; ---------------------------------------------------------------- b)
; Model matematic:
; maxim2(a, b) =
;   1. b , daca a = NIL
;   2. a , daca b = NIL
;   3. a , daca a > b
;   4. b , altfel
;
; maximL(l1...ln) =
;   1. NIL                                  , daca n = 0
;   2. maxim2(l1, maximL(l2...ln))          , daca l1 e atom numeric
;   3. maximL(l2...ln)                      , daca l1 e atom nenumeric
;   4. maxim2(maximL(l1), maximL(l2...ln))  , altfel (l1 e lista)
;
; (maxim2 A B) - A, B numere sau NIL (NIL = "nu exista numar")
; intoarce maximul dintre A si B; MAX nu se poate folosi direct cu NIL
(defun maxim2 (a b)
  (cond
    ((null a) b)
    ((null b) a)
    ((> a b) a)
    (t b)
  )
)

; (maxim-lista L) - L lista neliniara
; intoarce maximul atomilor numerici de pe orice nivel, NIL daca nu exista
; Fiecare apel recursiv se face o singura data, iar rezultatul trece prin
; maxim2, ca sa nu apara apeluri recursive repetate (C6 p1-3).
(defun maxim-lista (l)
  (cond
    ((null l) nil)
    ((numberp (car l)) (maxim2 (car l) (maxim-lista (cdr l))))
    ((atom (car l)) (maxim-lista (cdr l)))
    (t (maxim2 (maxim-lista (car l)) (maxim-lista (cdr l))))
  )
)
; (maxim-lista '(1 (a 7 (3 9)) b (2 (4)))) => 9
; (maxim-lista '(a (b c)))                 => NIL


; ---------------------------------------------------------------- c)
; Idee (ca la permutari, C9 p4-6): permutarile lui l1 l2...ln se obtin
; inserand l1 pe toate pozitiile in fiecare permutare a lui l2...ln.
;
; Model matematic:
; adaugaCap(x, L1 L2 ... Lk) =               (x la inceputul fiecarei liste)
;   1. ∅                                     , daca k = 0
;   2. (x ⊕ L1) ⊕ adaugaCap(x, L2...Lk)      , altfel
;
; insereaza(e, l1...ln) =                    (e pe toate pozitiile)
;   1. ((e))                                         , daca n = 0
;   2. (e l1...ln) ⊕ adaugaCap(l1, insereaza(e, l2...ln)) , altfel
;
; insereazaToate(e, P1 P2 ... Pk) =          (e in fiecare permutare Pi)
;   1. ∅                                                        , daca k = 0
;   2. insereaza(e, P1) ∪ insereazaToate(e, P2...Pk)            , altfel
;
; permutari(l1...ln) =
;   1. (∅)                                        , daca n = 0
;   2. insereazaToate(l1, permutari(l2...ln))     , altfel

; (adauga-cap X LL) - X element, LL lista de liste
; intoarce LL cu X adaugat la inceputul fiecarei liste
(defun adauga-cap (x ll)
  (cond
    ((null ll) nil)
    (t (cons (cons x (car ll)) (adauga-cap x (cdr ll))))
  )
)

; (insereaza E L) - E element, L lista liniara
; intoarce lista tuturor listelor obtinute inserand E pe fiecare pozitie din L
(defun insereaza (e l)
  (cond
    ((null l) (list (list e)))
    (t (cons (cons e l) (adauga-cap (car l) (insereaza e (cdr l)))))
  )
)
; (insereaza 1 '(2 3)) => ((1 2 3) (2 1 3) (2 3 1))

; (insereaza-toate E LP) - E element, LP lista de permutari
; intoarce toate listele obtinute inserand E pe orice pozitie in orice
; permutare din LP
(defun insereaza-toate (e lp)
  (cond
    ((null lp) nil)
    (t (append (insereaza e (car lp)) (insereaza-toate e (cdr lp))))
  )
)

; (permutari L) - L lista liniara
; intoarce lista tuturor permutarilor lui L
(defun permutari (l)
  (cond
    ((null l) (list nil))
    (t (insereaza-toate (car l) (permutari (cdr l))))
  )
)
; (permutari '(1 2 3)) => ((1 2 3) (2 1 3) (2 3 1) (1 3 2) (3 1 2) (3 2 1))


; ---------------------------------------------------------------- d)
; Model matematic: se elimina cate 2 elemente odata, fara numarare.
; par(l1...ln) =
;   1. T                 , daca n = 0
;   2. NIL               , daca n = 1
;   3. par(l3...ln)      , altfel
;
; (par L) - L lista
; intoarce T daca L are numar par de elemente pe primul nivel, NIL altfel
(defun par (l)
  (cond
    ((null l) t)
    ((null (cdr l)) nil)
    (t (par (cddr l)))
  )
)
; (par '(1 (2 3) 4 5)) => T
; (par '(1 2 3))       => NIL
