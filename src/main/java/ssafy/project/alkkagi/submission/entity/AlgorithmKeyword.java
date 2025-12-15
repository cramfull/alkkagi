package ssafy.project.alkkagi.submission.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlgorithmKeyword {

        MATH("수학",
            Set.of("수학","math","mathematics","수학문제")),

        IMPLEMENTATION("구현",
            Set.of("구현","implementation","impl","코딩","구현문제")),

        DP("다이나믹 프로그래밍",
            Set.of("다이나믹프로그래밍","dp","dynamicprogramming","동적계획법","동적계획","다프")),

        DATA_STRUCTURE("자료 구조",
            Set.of("자료구조","datastructure","ds","자료구조문제")),

        GRAPH_THEORY("그래프 이론",
            Set.of("그래프이론","graphtheory","graph","그래프")),

        GREEDY("그리디 알고리즘",
            Set.of("그리디","그리디알고리즘","greedy","탐욕","탐욕법")),

        STRING("문자열",
            Set.of("문자열","string","strings","str")),

        BRUTE_FORCE("브루트포스 알고리즘",
            Set.of("브루트포스","브루트포스알고리즘","bruteforce","완전탐색","exhaustive")),

        GRAPH_TRAVERSAL("그래프 탐색",
            Set.of("그래프탐색","graphsearch","graphtraversal","그래프순회")),

        SORTING("정렬",
            Set.of("정렬","sorting","sort","정렬알고리즘")),

        AD_HOC("애드 혹",
            Set.of("애드혹","adhoc","애드호크","adhoctask")),

        GEOMETRY("기하학",
            Set.of("기하학","geometry","기하","도형")),

        TREE("트리",
            Set.of("트리","tree","trees")),

        NUMBER_THEORY("정수론",
            Set.of("정수론","numbertheory","nt","수론")),

        SEGMENT_TREE("세그먼트 트리",
            Set.of("세그먼트트리","segmenttree","segtree","구간트리")),

        BINARY_SEARCH("이분 탐색",
            Set.of("이분탐색","binarysearch","bs","이진탐색")),

        CONSTRUCTIVE("해 구성하기",
            Set.of("해구성하기","constructive","solutionconstruction")),

        ARITHMETIC("사칙연산",
            Set.of("사칙연산","arithmetic","계산")),

        SIMULATION("시뮬레이션",
            Set.of("시뮬레이션","simulation","simulate","모의실험")),

        PREFIX_SUM("누적 합",
            Set.of("누적합","prefixsum","psum","부분합")),

        COMBINATORICS("조합론",
            Set.of("조합론","combinatorics","combination","조합")),

        BFS("너비 우선 탐색",
            Set.of("너비우선탐색","bfs","breadthfirstsearch","너비탐색")),

        MANY_CASES("많은 조건 분기",
            Set.of("많은조건분기","casework","manycases","조건분기")),

        SET_MAP("집합과 맵",
            Set.of("집합과맵","setmap","setandmap","맵집합")),

        BITMASKING("비트마스킹",
            Set.of("비트마스킹","bitmask","bitmasking","비트연산")),

        DFS("깊이 우선 탐색",
            Set.of("깊이우선탐색","dfs","depthfirstsearch","깊이탐색")),

        SHORTEST_PATH("최단 경로",
            Set.of("최단경로","shortestpath","shortestdistance","최단거리")),

        HASH_SET_MAP("해시를 사용한 집합과 맵",
            Set.of("해시를사용한집합과맵","hashsetmap","hashmap","hashset")),

        DIJKSTRA("데이크스트라",
            Set.of("데이크스트라","dijkstra","다익스트라")),

        SWEEPING("스위핑",
            Set.of("스위핑","sweeping","sweepline","스윕라인")),

        BACKTRACKING("백트래킹",
            Set.of("백트래킹","backtracking","되돌아가기","재귀탐색")),

        UNION_FIND("분리 집합",
            Set.of("분리집합","unionfind","dsu","disjointset","유니온파인드")),

        TREE_DP("트리에서의 다이나믹 프로그래밍",
            Set.of("트리다이나믹프로그래밍","treedp","treebaseddp")),

        TREE_SET_MAP("트리를 사용한 집합과 맵",
            Set.of("트리를사용한집합과맵","treesetmap","treemap")),

        PARSING("파싱",
            Set.of("파싱","parsing","문자열파싱")),

        PRIORITY_QUEUE("우선순위 큐",
            Set.of("우선순위큐","priorityqueue","pq","힙")),

        GAME_THEORY("게임 이론",
            Set.of("게임이론","gametheory","game")),

        PARAMETRIC_SEARCH("매개 변수 탐색",
            Set.of("매개변수탐색","parametricsearch","paramsearch")),

        DIVIDE_CONQUER("분할 정복",
            Set.of("분할정복","divideandconquer","dac","분할")),

        TWO_POINTER("두 포인터",
            Set.of("두포인터","twopointer","twopointers","포인터")),

        STACK("스택",
            Set.of("스택","stack","lifo")),

        PROBABILITY("확률론",
            Set.of("확률론","probability","확률")),

        PRIME_TEST("소수 판정",
            Set.of("소수판정","primetest","primality","소수확인")),

        LAZY_SEGMENT_TREE("느리게 갱신되는 세그먼트 트리",
            Set.of("느리게갱신되는세그먼트트리","lazysegmenttree","lazypropagation")),

        MAX_FLOW("최대 유량",
            Set.of("최대유량","maxflow","networkflow")),

        BITMASK_DP("비트필드를 이용한 다이나믹 프로그래밍",
            Set.of("비트dp","bitdp","bitmaskdp","bitmaskdynamicprogramming")),

        OFFLINE_QUERY("오프라인 쿼리",
            Set.of("오프라인쿼리","offlinequery","offlineprocessing")),

        FAST_POWER("분할 정복을 이용한 거듭제곱",
            Set.of("분할정복거듭제곱","fastpower","binaryexponentiation","pow")),

        KNAPSACK("배낭 문제",
            Set.of("배낭문제","knapsack","knapsackdp","0/1knapsack","01knapsack","unboundedknapsack")),

        RECURSION("재귀",
            Set.of("재귀","recursion","recursive")),

        COORDINATE_COMPRESSION("값 / 좌표 압축",
            Set.of("좌표압축","coordinatecompression","coordcompression","coordcompress","valuecompression","compresscoordinates")),

        BIG_INTEGER("임의 정밀도 / 큰 수 연산",
            Set.of("큰수","큰수연산","임의정밀도","arbitraryprecision","bigint","biginteger","bigintegerarith")),

        DAG("방향 비순환 그래프",
            Set.of("방향비순환그래프","dag","directedacyclicgraph","acyclicdigraph")),

        EUCLIDEAN("유클리드 호제법",
            Set.of("유클리드호제법","gcd","euclid","euclideanalgorithm","최대공약수","최대공약수gcd")),

        MST("최소 스패닝 트리",
            Set.of("최소스패닝트리","mst","minimumspanningtree","kruskal","prim","크루스칼","프림")),

        CONVEX_HULL("볼록 껍질",
            Set.of("볼록껍질","convexhull","convex","hull","grahamscan","monotonechain","그라함스캔","모노톤체인")),

        PREPROCESSING("런타임 전의 전처리",
            Set.of("전처리","preprocessing","preprocess","prerun","offlinepreprocess")),

        TOPOLOGICAL_SORT("위상 정렬",
            Set.of("위상정렬","topologicalsort","topsort","kahn","카한")),

        LINEAR_ALGEBRA("선형대수학",
            Set.of("선형대수학","linearalgebra","matrix","행렬")),

        SIEVE("에라토스테네스의 체",
            Set.of("에라토스테네스의체","에라토스테네스체","sieve","eratosthenes","primessieve")),

        BIPARTITE_MATCHING("이분 매칭",
            Set.of("이분매칭","bipartitematching","bipartite","matching","hopcroftkarp","hopcroft-karp","호프크로프트카프")),

        INCLUSION_EXCLUSION("포함 배제의 원리",
            Set.of("포함배제","포함배제의원리","inclusionexclusion","pie","principleofinclusionexclusion")),

        LCA("최소 공통 조상",
            Set.of("최소공통조상","lca","lowestcommonancestor","binarylifting","이진리프팅")),

        GRID_GRAPH("격자 그래프",
            Set.of("격자그래프","gridgraph","grid","격자","2dgrid")),

        SPARSE_ARRAY("희소 배열",
            Set.of("희소배열","sparsearray","sparse")),

        HASHING("해싱",
            Set.of("해싱","hashing","hash","해시","rollinghash","polynomialhash","해시함수")),

        RANDOMIZATION("무작위화",
            Set.of("무작위화","randomization","random","rng","랜덤")),

        FLOYD_WARSHALL("플로이드–워셜",
            Set.of("플로이드워셜","플로이드-워셜","floydwarshall","floyd-warshall","floyd","allpairsshortestpath","apsp")),

        MOD_INVERSE("모듈로 곱셈 역원",
            Set.of("모듈러역원","모듈로곱셈역원","modinverse","modularinverse","inversemod","역원")),

        SCC("강한 연결 요소",
            Set.of("강한연결요소","scc","stronglyconnectedcomponent","kosaraju","tarjan","코사라주","타잔")),

        SMALL_TO_LARGE("작은 집합에서 큰 집합으로 합치는 테크닉",
            Set.of("smalltolarge","dsuontree","dsuontrees","smalltolargetechnique","smalltolargetrick","작은집합큰집합","스몰투라지")),

        SEGMENT_INTERSECTION("선분 교차 판정",
            Set.of("선분교차","선분교차판정","segmentintersection","segmentsintersection","lineintersection","ccw","orientations")),

        BACKTRACK("역추적",
            Set.of("역추적","backtrack","reconstruction","traceback","pathreconstruction")),

        FFT("고속 푸리에 변환",
            Set.of("고속푸리에변환","fft","fastfouriertransform","convolution","다항식곱")),

        CALCULUS("미적분학",
            Set.of("미적분학","calculus","derivative","integral","미분","적분")),

        PARITY("홀짝성",
            Set.of("홀짝성","parity","odd","even","홀짝")),

        TRIE("트라이",
            Set.of("트라이","trie","prefixtrie","dictionarytrie","접두사트리")),

        SQRT_DECOMPOSITION("제곱근 분할법",
            Set.of("제곱근분할","제곱근분할법","sqrtdecomposition","sqrtdecomp","mo","블록분할","blockdecomposition")),

        DEQUE("덱",
            Set.of("덱","deque","doubleendedqueue")),

        GEOMETRY_3D("3차원 기하학",
            Set.of("3차원기하학","3dgeometry","3d","geometry3d","공간기하")),

        TERNARY_SEARCH("삼분 탐색",
            Set.of("삼분탐색","ternarysearch","trinarysearch","삼분")),

        HEURISTIC("휴리스틱",
            Set.of("휴리스틱","heuristic","heuristics")),

        SUFFIX_ARRAY_LCP("접미사 배열과 lcp 배열",
            Set.of("접미사배열","lcp","접미사배열lcp","suffixarray","suffixarraylcp","kasai","카사이")),

        EULER_PATH_TECHNIQUE("오일러 경로 테크닉",
            Set.of("오일러경로테크닉","eulerpathtechnique","eulertechnique","eulertrailtechnique")),

        SPRAGUE_GRUNDY("스프라그–그런디 정리",
            Set.of("스프라그그런디","spraguegrundy","grundy","nim","게임그런디")),

        MIN_COST_MAX_FLOW("최소 비용 최대 유량",
            Set.of("최소비용최대유량","mcmf","mincostmaxflow","mincostflow","spfa","successiveshortestaugmentingpath")),

        SLIDING_WINDOW("슬라이딩 윈도우",
            Set.of("슬라이딩윈도우","slidingwindow","window","twoqueuewindow")),

        CENTROID("센트로이드",
            Set.of("센트로이드","centroid","treecentroid","무게중심")),

        CONVEX_HULL_OPT("볼록 껍질을 이용한 최적화",
            Set.of("볼록껍질최적화","convexhulloptimization","cht","convexhulltrick","convexhulldp","라이차오","lichao")),

        PYTHAGORAS("피타고라스 정리",
            Set.of("피타고라스정리","pythagoras","pythagoreantheorem","직각삼각형")),

        MEET_IN_THE_MIDDLE("중간에서 만나기",
            Set.of("중간에서만나기","meetinthemiddle","mitm","halfsearch")),

        PERMUTATION_CYCLE("순열 사이클 분할",
            Set.of("순열사이클","순열사이클분할","permutationcycle","cycledecomposition")),

        BITSET("비트 집합",
            Set.of("비트집합","bitset","bitsetdp","bitsetoptimization")),

        LIS("가장 긴 증가하는 부분 수열 문제",
            Set.of("가장긴증가하는부분수열","lis","longestincreasingsubsequence","increasingsubsequence")),

        PRIME_FACTOR("소인수분해",
            Set.of("소인수분해","primefactorization","factorization","pf","primefactors")),

        KMP("kmp",
            Set.of("kmp","knuthmorrispratt","patternmatching","문자열매칭")),

        GAUSS("가우스 소거법",
            Set.of("가우스소거","가우스소거법","gauss","gaussianelimination","linear_equations","연립방정식")),

        HLD("heavy-light 분할",
            Set.of("heavylight분할","hld","heavy-lightdecomposition","heavylightdecomposition","트리분해","트리쿼리")),

            LINEARITY_OF_EXPECTATION("기댓값의 선형성",
                Set.of("기댓값의선형성","linearityofexpectation","expectationlinearity","expectedvalue")),

            BIPARTITE_GRAPH("이분 그래프",
                Set.of("이분그래프","bipartitegraph","bipartite")),

            POLYGON_AREA("다각형의 넓이",
                Set.of("다각형넓이","polygonarea","areaofpolygon","shoelace","shoelaceformula")),

            MAX_FLOW_MIN_CUT("최대 유량 최소 컷 정리",
                Set.of("최대유량최소컷","maxflowmincut","mincut","maxflowmincuttheorem")),

            CENTROID_DECOMPOSITION("센트로이드 분할",
                Set.of("센트로이드분할","centroiddecomposition","centroidtree")),

            DIFF_ARRAY("차분 배열 트릭",
                Set.of("차분배열","차분배열트릭","differencearray","diffarray","imos","이모스")),

            PHYSICS("물리학",
                Set.of("물리학","physics")),

            ZERO_ONE_BFS("0-1 너비 우선 탐색",
                Set.of("01bfs","0-1bfs","zeronebfs","01너비우선탐색")),

            EULER_PATH("오일러 경로",
                Set.of("오일러경로","eulerpath","eulertrail")),

            FERMAT("페르마의 소정리",
                Set.of("페르마의소정리","fermatslittle","fermattheorem")),

            TWO_SAT("2-sat",
                Set.of("2sat","twosat","sat2")),

            ARTICULATION("단절점과 단절선",
                Set.of("단절점","단절선","articulation","articulationpoint","bridge")),

            QUEUE("큐",
                Set.of("큐","queue","fifo")),

            FLOOD_FILL("플러드 필",
                Set.of("플러드필","floodfill","fill","영역채우기")),

            TSP("외판원 순회 문제",
                Set.of("외판원순회","tsp","travelingsalesman","travelingsalesmanproblem")),

            PIGEONHOLE("비둘기집 원리",
                Set.of("비둘기집원리","pigeonhole","pigeonholeprinciple","dirichlet")),

            FUNCTIONAL_GRAPH("함수형 그래프",
                Set.of("함수형그래프","functionalgraph","functiongraph")),

            PERSISTENT_SEGMENT_TREE("퍼시스턴트 세그먼트 트리",
                Set.of("퍼시스턴트세그먼트트리","persistentsegmenttree","persistentsegtree")),

            PLANAR_GRAPH("평면 그래프",
                Set.of("평면그래프","planargraph","planarity")),

            EULER_TOTIENT("오일러 피 함수",
                Set.of("오일러피함수","eulertotient","phi","totient")),

            DEQUE_RANGE_MAX("덱을 이용한 구간 최댓값 트릭",
                Set.of("덱구간최댓값","dequeoptimization","slidingwindowmaximum","monotonicdeque")),

            DIGIT_DP("자릿수를 이용한 다이나믹 프로그래밍",
                Set.of("자릿수dp","digitdp","digitdynamicprogramming")),

            BICONNECTED("이중 연결 요소",
                Set.of("이중연결요소","biconnected","biconnectedcomponent","bcc")),

            POINT_IN_POLYGON("볼록 다각형 내부의 점 판정",
                Set.of("다각형내부점","pointinpolygon","pip","insidepolygon")),

            LINKED_LIST("연결 리스트",
                Set.of("연결리스트","linkedlist","list")),

            CRT("중국인의 나머지 정리",
                Set.of("중국인의나머지정리","crt","chineseremainder")),

            GENERATING_FUNCTION("생성 함수",
                Set.of("생성함수","generatingfunction","gf")),

            TREE_FORWARD_DP("트리에서의 전방향 다이나믹 프로그래밍",
                Set.of("트리전방향dp","treeforwarddp","treedpforward")),

            ANGLE_SORT("각도 정렬",
                Set.of("각도정렬","anglesort","polarangle")),

            MO("mo's",
                Set.of("mos","mo","mosalgorithm","모스알고리즘")),

            CACTUS("선인장",
                Set.of("선인장","cactus","cactusgraph")),

            EXTENDED_EUCLIDEAN("확장 유클리드 호제법",
                Set.of("확장유클리드","extendedeuclid","extendedgcd","egcd")),

            TREE_DIAMETER("트리의 지름",
                Set.of("트리지름","treediameter","diameteroftree")),

            BELLMAN_FORD("벨만–포드",
                Set.of("벨만포드","bellmanford","bellman","bfalgorithm")),

            SPLAY_TREE("스플레이 트리",
                Set.of("스플레이트리","splaytree","splay")),

            DIVIDE_CONQUER_OPT("분할 정복을 사용한 최적화",
                Set.of("분할정복최적화","divideandconqueroptimization","dncoptimization","aliensdp")),

            INVARIANT("불변량 찾기",
                Set.of("불변량","invariant","invariantfinding")),

            PARALLEL_BINARY_SEARCH("병렬 이분 탐색",
                Set.of("병렬이분탐색","parallelbinarysearch","pbs")),

            MAX_SUBARRAY("최대 부분 배열 문제",
                Set.of("최대부분배열","maximumsubarray","kadane","kadanes")),

            HARMONIC("조화수",
                Set.of("조화수","harmonicnumber","harmonic")),

            HALF_PLANE("반평면 교집합",
                Set.of("반평면교집합","halfplaneintersection","hpi")),

            ROTATING_CALIPERS("회전하는 캘리퍼스",
                Set.of("회전하는캘리퍼스","rotatingcalipers","calipers")),

            EULER_CHARACTERISTIC("오일러 지표 (χ=v-e+f)",
                Set.of("오일러지표","eulercharacteristic","eulerformula")),

            SUBSET_SUM_DP("부분집합의 합 다이나믹 프로그래밍",
                Set.of("부분집합합dp","subsetsumdp","subsetsum")),

            REGEX("정규 표현식",
                Set.of("정규표현식","regex","regexp")),

            FUNCTION_SHAPE_OPT("함수 개형을 이용한 최적화",
                Set.of("함수개형최적화","functionshapeoptimization","convexfunctionopt")),

            MULTI_DIM_SEGMENT_TREE("다차원 세그먼트 트리",
                Set.of("다차원세그먼트트리","multidimensionalsegmenttree","2dsegmenttree","kdtree")),

            MANACHER("매내처",
                Set.of("매내처","manacher","palindromealgorithm")),

            DEQUE_DP("덱을 이용한 다이나믹 프로그래밍",
                Set.of("덱dp","dequedp","dequeoptimizationdp")),
        AHO_CORASICK("아호-코라식",
            Set.of("아호코라식","ahocorasick","acautomaton","multistringmatching")),

        MILLER_RABIN("밀러–라빈 소수 판별법",
            Set.of("밀러라빈","millerrabin","primalitytest","probableprime")),

        POLLARD_RHO("폴라드 로",
            Set.of("폴라드로","pollardrho","integerfactorization","fastfactorization")),

        MOBIUS("뫼비우스 반전 공식",
            Set.of("뫼비우스","mobius","mobiusinversion","mobiusfunction")),

        TREE_ISOMORPHISM("트리 동형 사상",
            Set.of("트리동형","treeisomorphism","isomorphictrees")),

        MERGE_SORT_TREE("머지 소트 트리",
            Set.of("머지소트트리","mergesorttree","mergetree")),

        LCS("최장 공통 부분 수열 문제",
            Set.of("lcs","최장공통부분수열","longestcommonsubsequence")),

        NUMERICAL_ANALYSIS("수치해석",
            Set.of("수치해석","numericalanalysis","numerics")),

        CONCAVE_POINT_IN_POLYGON("오목 다각형 내부의 점 판정",
            Set.of("오목다각형내부점","concavepolygon","pointinconcavepolygon")),

        PROFILE_DP("커넥션 프로파일을 이용한 다이나믹 프로그래밍",
            Set.of("프로파일dp","profiledp","connectionprofiledp")),

        RABIN_KARP("라빈–카프",
            Set.of("라빈카프","rabinkarp","stringhashsearch")),

        SIMULATED_ANNEALING("담금질 기법",
            Set.of("담금질","simulatedannealing","annealing","sa")),

        CARTESIAN_TREE("데카르트 트리",
            Set.of("데카르트트리","cartesiantree")),

        HALL("홀의 결혼 정리",
            Set.of("홀의결혼정리","hallstheorem","hall")),

        LINK_CUT_TREE("링크/컷 트리",
            Set.of("링크컷트리","linkcuttree","lct")),

        BERLEKAMP_MASSEY("벌리캠프–매시",
            Set.of("벌리캠프매시","berlekampmassey","linearrecurrence")),

        STATISTICS("통계학",
            Set.of("통계학","statistics","stat")),

        OFFLINE_DYNAMIC_CONNECTIVITY("오프라인 동적 연결성 판정",
            Set.of("오프라인동적연결성","offlinedynamicconnectivity","dynamicconnectivity")),

        HUNGARIAN("헝가리안",
            Set.of("헝가리안","hungarian","assignmentproblem")),

        Z_ALGORITHM("z",
            Set.of("z","zalgorithm","zfunction")),

        ALIENS_TRICK("aliens 트릭",
            Set.of("alienstrick","aliens","alienoptimization")),

        TREE_COMPRESSION("트리 압축",
            Set.of("트리압축","treecompression","compressedtree")),

        BOOLEAN_GEOMETRY("도형에서의 불 연산",
            Set.of("불연산","booleangeometry","polygonboolean")),

        LI_CHAO("리–차오 트리",
            Set.of("리차오트리","lichaotree","linecontainer")),

        LINEAR_PROGRAMMING("선형 계획법",
            Set.of("선형계획법","linearprogramming","lp","simplex")),

        XOR_BASIS("배타적 논리합 기저 (gf(2))",
            Set.of("xor기저","xorbasis","linearbasisspace","gf2")),

        VORONOI("보로노이 다이어그램",
            Set.of("보로노이다이어그램","voronoi","voronoidiagram")),

        LUCAS("뤼카 정리",
            Set.of("뤼카정리","lucastheorem","lucas")),

        DUAL_GRAPH("쌍대 그래프",
            Set.of("쌍대그래프","dualgraph")),

        GREEN("그린 정리",
            Set.of("그린정리","greentheorem")),

        CIRCULATION("서큘레이션",
            Set.of("서큘레이션","circulation","circulationflow")),

        DUALITY("쌍대성",
            Set.of("쌍대성","duality")),

        SEGMENT_TREE_BEATS("세그먼트 트리 비츠",
            Set.of("세그먼트트리비츠","segmenttreebeats","beats")),

        POLY_INTERPOLATION("다항식 보간법",
            Set.of("다항식보간","polynomialinterpolation","lagrange","라그랑주")),

        GENERAL_MATCHING("일반적인 매칭",
            Set.of("일반매칭","generalmatching","blossom")),

        MONOTONIC_QUEUE_OPT("단조 큐를 이용한 최적화",
            Set.of("단조큐","monotonicqueue","dequeoptimization")),

        MATROID("매트로이드",
            Set.of("매트로이드","matroid")),

        SUFFIX_TREE("접미사 트리",
            Set.of("접미사트리","suffixtree","ukkonen")),

        PICK("픽의 정리",
            Set.of("픽의정리","pickstheorem")),

        LINEAR_RECURRENCE("다항식을 이용한 선형점화식 계산",
            Set.of("선형점화식","linearrecurrence","kitamasa","berlekampmassey")),

        GEOMETRY_4D("4차원 이상의 기하학",
            Set.of("4d기하학","higherdimensiongeometry","ndgeometry")),

        DISCRETE_LOG("이산 로그",
            Set.of("이산로그","discretelog","babygiantstep","bsgs")),

        MIN_ENCLOSING_CIRCLE("최소 외접원",
            Set.of("최소외접원","minenclosingcircle","smallestenclosingcircle")),

        TREE_DECOMPOSITION("트리 분할",
            Set.of("트리분할","treedecomposition")),

        CDQ("cdq 분할 정복",
            Set.of("cdq","cdqdivideandconquer")),

        BURNSIDE("번사이드 보조정리",
            Set.of("번사이드","burnside","burnsidelemma")),

        DEGREE_SEQUENCE("차수열",
            Set.of("차수열","degreesequence","graphsequence")),

        TOP_TREE("탑 트리",
            Set.of("탑트리","toptree")),

        BIDIRECTIONAL_SEARCH("양방향 탐색",
            Set.of("양방향탐색","bidirectionalsearch","bibfs")),

        DOMINATOR_TREE("도미네이터 트리",
            Set.of("도미네이터트리","dominatortree")),

        DIFFERENTIAL_ATTACK("차분 공격",
            Set.of("차분공격","differentialattack")),

        UTF8("utf-8 입력 처리",
            Set.of("utf8","utf8input","unicodeinput")),

        BULLDOZER("bulldozer 트릭",
            Set.of("bulldozer","bulldozertrick")),

        PALINDROME_TREE("회문 트리",
            Set.of("회문트리","palindrometree","eertree")),

        DISCRETE_SQRT("이산 제곱근",
            Set.of("이산제곱근","discretesqrt","tonellishanks")),

        DANCING_LINKS("춤추는 링크",
            Set.of("춤추는링크","dancinglinks","dlx")),

        KNUTH_X("크누스 x",
            Set.of("크누스x","knuthx","exactcover")),

        STABLE_MARRIAGE("안정 결혼 문제",
            Set.of("안정결혼","stablemarriage","galeshapley")),

        GRADIENT_DESCENT("경사 하강법",
            Set.of("경사하강","gradientdescent","gd")),

        LINDSTROM("린드스트롬–게셀–비엔노 보조정리",
            Set.of("린드스트롬","lindstrom","lgv")),

        PISANO("피사노 주기",
            Set.of("피사노주기","pisano","fibonacciperiod")),

        DELAUNAY("델로네 삼각분할",
            Set.of("델로네","delaunay","delaunaytriangulation")),

        BAYES("베이즈 정리",
            Set.of("베이즈","bayes","bayestheorem")),

        ROPE("로프",
            Set.of("로프","rope","balancedstring")),

        FLOOR_SUM("유리 등차수열의 내림 합",
            Set.of("바닥합","floorsum","floorarithmeticprogression")),

        KNUTH_OPT("크누스 최적화",
            Set.of("크누스최적화","knuthoptimization","optimizeintervaldp")),

        MULTI_ASSIGN("다중 대입값 계산",
            Set.of("다중대입","multiassign","assignmentcomputation")),

        BITSET_LCS("비트 집합을 이용한 최장 공통 부분 수열 최적화",
            Set.of("비트lcs","bitsetlcs","lcsoptimization")),

        HIRSCHBERG("히르쉬버그",
            Set.of("히르쉬버그","hirschberg","lcsspaceoptimization")),

        CURRENT_GRAPH("현 그래프",
            Set.of("현그래프","currentgraph")),

        BIRTHDAY("생일 문제",
            Set.of("생일문제","birthdayproblem","birthdayparadox")),

        KINETIC_SEGMENT_TREE("키네틱 세그먼트 트리",
            Set.of("키네틱세그먼트트리","kineticsegmenttree")),

        DIRECTED_MST("유향 최소 스패닝 트리",
            Set.of("유향mst","directedmst","edmonds")),

        STOER_WAGNER("스토어–바그너",
            Set.of("스토어바그너","stoerwagner","globalmincut")),

        EXP_LIFTING("지수승강 보조정리",
            Set.of("지수승강","exponentlifting","liftingtheexponent")),

        DIAL("다이얼",
            Set.of("다이얼","dial","dialalgorithm")),

        HACKENBUSH("하켄부시 게임",
            Set.of("하켄부시","hackenbush","combinatorialgame")),

        BOYER_MOORE("보이어–무어 다수결 투표",
            Set.of("보이어무어","boyermoore","majorityvote")),

        RED_BLACK_TREE("레드-블랙 트리",
            Set.of("레드블랙트리","redblacktree","rbt"));


        private final String dbName;
        private final Set<String> keywordSet;

        public static List<String> findAll(String keyword) {
                String normalized = normalize(keyword);
                List<String> resultList = new ArrayList<>();
                for (AlgorithmKeyword k : values()) {
                        for (String nameKeyword : k.keywordSet) {
                                if (nameKeyword.contains(normalized)) {
                                        resultList.add(k.dbName);
                                }
                        }
                }
                return resultList;
        }

        public static String normalize(String str){
                return str.trim().toLowerCase().replaceAll(" ", "");
        }
}
