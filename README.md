# princeton-projects-portfolio

3 representative projects showcasing graph algorithms, dynamic programming, and applied detection methods



PROJECTS



1\) WordNet (Graph Algorithms)

Implements a simplified WordNet query engine on a rooted DAG and an “outcast” detector.



Highlights:

\- Builds a semantic graph from synsets + hypernyms

\- Supports noun lookup, semantic distance, and shortest common ancestor (SCA) queries

\- Identifies the “outcast” noun in a set by total WordNet distance



Core files:

\- WordNet.java

\- ShortestCommonAncestor.java

\- Outcast.java





2\) Seam Carving (Dynamic Programming)

Content-aware image resizing by removing low-energy seams.



Highlights:

\- Computes pixel energy

\- Finds minimum-energy horizontal/vertical seams using dynamic programming

\- Removes seams to resize images while preserving important content



Core file:

\- SeamCarver.java





3\) Fraud Detection (Boosting + Clustering)

Simplified fraud detection pipeline using a boosting-style classifier with weak learners and a clustering-based reduction step.



Highlights:

\- Trains decision-stump weak learners with weighted error

\- Iteratively updates example weights and aggregates learners via voting

\- Uses clustering to group/aggregate features prior to classification (course method)



Core files:

\- BoostingAlgorithm.java

\- WeakLearner.java

\- Clustering.java



