# P05_KDTrees

# Author

|                              |                            |
|------------------------------|----------------------------|
| Name                         | Dreamsbootleg              |
| Partner(s)                   | Redacted for Privacy reasons |
| Operating system             | laptops                    |
| Hours to complete assignment | 40+ hours                  |
| Additional help              | COS 265 TA and Dr. Denning |

# Implementations

Brute-Force Search
------------------

- Describe how you implemented `PSBruteForce`.
    - PsBruteForce was implemented using the RedBlackBST data structure. We insert the point with the value into the
      BST, and use the BST to get the value at that point. The same thing happens for contains() and isEmpty(). To make
      points run in constant time, the use of a Stack was implemented to keep track of all the points. The minimum and
      maximum points were updated anytime we inserted another point

kd-Tree Node
--------------

- Describe how you implemented `PSKDTree`
    - PSKDTree uses a binary search tree. The nodes contain a point, a value, a direction, and pointers to a left and
      right node. Traveling the tree involves recursing the tree to find and insert nodes into the tree. Seperate
      recursing functions were created for put(), get(), and nearest().Just like with the BruteForce implementation, a
      stack is used to keep track of all points in the collection and the size of the collection.
- Describe the `Node` data type you used to implement the 2d tree data structure.
    - The Node simply contains a point, value, Partition.Compare dir, along with a left and right pointers.

Nearest Neighbor
------------------

- Describe your method for nearest neighbor search in a brute force and kd tree.
    - BruteForce
        - The BruteForce implementation of nearest takes all points and puts them in a Maximum Priority Queue.
    - The PSKDTree implementation of nearest works by recursing down the left and right nodes depending on which side
      the cursor is on. It checks to see if that point is closer than the minimum tracked so far. Once it recurses back
      up, it checks to see if it needs to check the opposite side. It does this by taking the absolute distance of the
      point and cursor's x or y position depending on direction. It then subsequently checks those nodes and returns the
      minPoint.

# Analysis

## Memory

Using the 64-bit memory cost model from the textbook and lecture, give the total memory usage in bytes of your 2d tree
data structure as a function of the number of points $N$.
Use tilde notation to simplify your answer (i.e., keep the leading coefficient and discard lower-order terms).
Include the memory for all referenced objects (including `Node` and `Point` objects) except for `Value` objects (because
the type is unknown and the object is owned by the client).
Also, include the memory for all referenced objects, including any references to the `Direction` enum.

| instance of                |    bytes    |
|----------------------------|:-----------:|
| `Point`                    |    $~96$    |
| `PSKDTree` with $N$ points | $\sim ~96N$ |

## Runtime

- How many nearest neighbor calculations can your brute-force implementation perform per second for `input100K.txt` (
  100,000 points) and `input1M.txt` (1 million points), where the query points are random points in the unit square?
- Explain how you determined the operations per second.

NOTE: Do not count the time to read in the points from file or to build the data structure!

Repeat the questions above with the 2d tree implementation.

| file            | brute force |     2d tree |
|-----------------|------------:|------------:|
| `input100K.txt` |    $153.75$ | $900884.67$ |
| `input1M.txt`   |      $6.38$ | $145137.88$ |

Known bugs / limitations
-------------------------

- What bugs or limitations were troublesome?
- What bugs or limitations still remain?
- Are these bugs or limitations a problem in your implementation, algorithm, or something else?
- How do you know that you did not miss a bug?
- What additional tests did you run to ensure that your implementations are correct?

# Reflection

- Describe whatever help (if any) that you received.
- Don't include readings, lectures, but do include any help from people (including course staff, lab TAs, classmates,
  and friends) and attribute them by name.
- How did you discuss the problem with others? (ex: white-board algorithms, looking over code for bugs, looking at print
  out results, etc.)
- Since this is a small group assignment, give one sentence explaining what each of you contributed.
- Describe any serious problems you encountered.
- How much time did you spend writing new code, debugging code, thinking about the algorithms, discussing with someone
  else, running tests, writing comments and documentation, etc.?
- List any other comments here. Feel free to provide any feedback on how much you learned from doing the assignment, and
  whether you enjoyed doing it.
    - I recieved help from COS 265 TAs and Dr.Denning. 