# Abstract environment for functions

This is where most of the magic happens. In this registry, we must supply a 
**library model** (i.e. a big table, in which the rows are function names) for
each domain we want to analyze. The first **abstract domain** (or lattice) we 
are describing is the nil domain, and this environment is supposed to catch
programming mistakes related to passing nil in places where it isn't supposed to
be: (+ 1 nil). At the same time, we don't want to make the programmer's life
miserable: (assoc nil :age 40) is <mark>[perfectly valid](https://ericnormand.me/article/nil-punning)</mark> and will
not throw, thus, we shouldn't flag every nil.

In the thesis I'll describe each entry in these tables as an **abstract 
transformer**. It means that the description I'm providing is the best
approximation for the nil domain.

## Taxonomy for the nil domain

After other lattices are concretely implemented, the section below will be
generalized, but for now, we're mixing a general description of how these 
tables work, with the nil domain.

### Hits

1. Hard-hits: any type of hit in which the execution halts, ex: (+ 1 nil).
2. Soft-hits: nil-punning, ex: (get nil :a)
3. Neutral: nil being passed as a value: (get {nil :a} nil)

Our domain has #{:nil :not-nil} (aka top) #{:not-nil} and #{:nil}, each set 
describing the abstract values of the arguments being received by the function.
For hard-hits we flag both :nil and top, differentiating "it may halt" from 
"it definitely halts".

For soft-hits, we only flag :nil. Tops may be added in the future as a custom
flag to the program, but I need to restrict how loud and picky it is, otherwise
it'll be unusable.

### Arities: fixed arity

Functions with fixed arities have a very direct approach for their 
categorization (we list each argument position in one of the sets). The rules 
are as follows:

1. Each position must be in a category (hard, soft, neutral);
2. No position can be in two categories at the same time.

Example:

:clojure.core/instance? {:hard #{0}
                         :soft #{1}}

because (instance? nil "abc") throws, and (instance? String nil) doesn't.

### Arities: multi-arity

Same thing as fixed-arity, the only difference is that we add a line for each
arity of the function

### Arities: variadic

Some functions in Clojure accept any number of arguments. As we cannot create
infinite entries, there must be a way to abstract them.

Every category (:hard, :soft, :neutral) is always a set. A set holds only
numbers (fixed positions), :last and {:from NUMBER}.

1. {:from NUMBER} - position NUMBER and every later one (inclusive)
   ex: (conj nil :foo). conj is soft at 0 and neutral from 1:
   :soft #{0} :neutral #{{:from 1}}
   we use from to indicate all arguments as well
   ex: (str "a" nil nil nil "B"). Every position of str is soft:
   :soft #{{:from 0}}

2. :last - the last position of the call
   ex: (reduce + nil). The collection is always the last argument, but
   reduce accepts an init, and the coll moves itself from position 1 to 2, thus
   :soft #{:last}