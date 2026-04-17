package com.cline.monitor.util

/**
 * 树排序算法（基于二叉搜索树）
 * 时间复杂度: 平均 O(n log n)，最坏 O(n²)
 * 空间复杂度:new O(n)
 * 稳定排序: 否
 */
object TreeSort {

    /**
     * 二叉搜索树节点
     */
    class TreeNode(var value: Int) {
        var left: TreeNode? = null
        var right: TreeNode? = null
    }

    /**
     * 对 IntArray 进行树排序
     * @param arr 要排序的数组
     * @return 排序后的新数组
     */
    fun sort(arr: IntArray): IntArray {
        if (arr.isEmpty()) return intArrayOf()
        
        // 构建 BST
        var root: TreeNode? = null
        for (value in arr) {
            root = insert(root, value)
        }
        
        // 中序遍历收集有序元素
        val result = mutableListOf<Int>()
        inorderTraversal(root, result)
        return result.toIntArray()
    }

    /**
     * 对 List<Int> 进行树排序
     * @param list 要排序的列表
     * @return 排序后的新列表
     */
    fun sort(list: List<Int>): List<Int> {
        if (list.isEmpty()) return emptyList()
        
        var root: TreeNode? = null
        for (value in list) {
            root = insert(root, value)
        }
        
        val result = mutableListOf<Int>()
        inorderTraversal(root, result)
        return result
    }

    /**
     * 插入节点到 BST
     */
    private fun insert(node: TreeNode?, value: Int): TreeNode {
        if (node == null) {
            return TreeNode(value)
        }
        if (value < node.value) {
            node.left = insert(node.left, value)
        } else if (value > node.value) {
            node.right = insert(node.right, value)
        }
        // value == node.value 时，不插入重复值
        return node
    }

    /**
     * 中序遍历 BST（得到有序序列）
     */
    private fun inorderTraversal(node: TreeNode?, result: MutableList<Int>) {
        if (node == null) return
        inorderTraversal(node.left, result)
        result.add(node.value)
        inorderTraversal(node.right, result)
    }

    /**
     * 泛型版本的树排序
     */
    fun <T> sort(items: List<T>, comparator: (T, T) -> Int): List<T> {
        if (items.isEmpty()) return emptyList()

        class GenTreeNode(var value: T) {
            var left: GenTreeNode? = null
            var right: GenTreeNode? = null
        }

        fun insert(node: GenTreeNode?, item: T): GenTreeNode {
            if (node == null) return GenTreeNode(item)
            when {
                comparator(item, node.value) < 0 -> node.left = insert(node.left, item)
                comparator(item, node.value) > 0 -> node.right = insert(node.right, item)
            }
            return node
        }

        fun inorder(node: GenTreeNode?, result: MutableList<T>) {
            if (node == null) return
            inorder(node.left, result)
            result.add(node.value)
            inorder(node.right, result)
        }

        var root: GenTreeNode? = null
        for (item in items) {
            root = insert(root, item)
        }
        val result = mutableListOf<T>()
        inorder(root, result)
        return result
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // 测试用例
        val array1 = intArrayOf(64, 34, 25, 12, 22, 11, 90)
        println("原始数组: ${array1.contentToString()}")
        println("排序后:   ${sort(array1).contentToString()}")

        val list = listOf(3, 1, 4, 1, 5, 9, 2, 6)
        println("List排序: ${sort(list)}")

        // 泛型测试
        val strings = listOf("banana", "apple", "cherry", "date")
        println("字符串排序: ${sort(strings) { a, b -> a.compareTo(b) }}")
    }
}
