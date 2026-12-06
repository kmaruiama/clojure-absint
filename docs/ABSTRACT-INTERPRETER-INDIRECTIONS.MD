# Indirections

Our interpreter has two ways through which information can flow: downwards,
when a parent passes its context to its children, and upwards, when a child is
interpreted into a value, which it returns to its parent.

A recur's arguments must flow upwards to its loop, for Kleene's fixpoint 
algorithm, which adds another instance of what must flow upwards, besides the 
values. To avoid doing that, we use atoms.

For each pass through a loop's body, the loop creates a fresh "recurs" atom and
passes it down to the body through the context. Every recur that is reached adds
its arguments to the atom, so at the end of the pass it holds a vector of
vectors (with each vector being a recur we found along the way). These are
joined with the current bindings to get the next ones.

It's a local and contained indirection, which I chose because the other option
(polluting every interpreter clause with machinery and plumbing, e.g. making
each one return a hypothetical Recur record and adding a clause to "if" that 
joins them) felt worse, currently. We would be mixing the interpreter's 
machinery with the abstract values it computes, which I want to keep at a 
minimum to make the code as easy to understand as possible.